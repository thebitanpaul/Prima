package com.example.kelineyt.fragments.shopping

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.kelineyt.BuildConfig

import com.example.kelineyt.R
import com.example.kelineyt.activities.LoginRegisterActivity
import com.example.kelineyt.becomeaseller
import com.example.kelineyt.databinding.FragmentProfileBinding
import com.example.kelineyt.selleroptions
import com.example.kelineyt.util.Resource
import com.example.kelineyt.util.showBottomNavigationView
import com.example.kelineyt.viewmodel.ProfileViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest

@AndroidEntryPoint
class ProfileFragment : Fragment() {
    private lateinit var binding: FragmentProfileBinding
    val viewModel by viewModels<ProfileViewModel>()

    private lateinit var auth : FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentProfileBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Check the user's sign-in method and apply the logic accordingly
        checkUserSignInMethodAndStatus()


        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(resources.getString(R.string.default_web_client_id))
            .requestEmail()
            .build()


        auth = FirebaseAuth.getInstance()
        googleSignInClient = GoogleSignIn.getClient(requireActivity(), gso)

        binding.constraintProfile.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_userAccountFragment)
        }

        binding.linearAllOrders.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_ordersFragment)
        }

        binding.linearBilling.setOnClickListener {
            val action = ProfileFragmentDirections.actionProfileFragmentToBillingFragment(
                0f,
                emptyArray(),
                false
            )
            findNavController().navigate(action)
        }


        binding.linearBecomeASeller.setOnClickListener {
            // Start your Java class directly using an Intent
            val intent = Intent(context, becomeaseller::class.java)
            startActivity(intent)
        }






        binding.linearLogOut.setOnClickListener {
            auth.signOut()

            googleSignInClient.revokeAccess().addOnCompleteListener {
                if (it.isSuccessful) {
                    // Redirect to your login or registration activity
                    val intent = Intent(requireActivity(), LoginRegisterActivity::class.java)
                    startActivity(intent)
                    requireActivity().finish()
                } else {
                    // Handle the case where revoking access fails
                    viewModel.logout()
                    val intent = Intent(requireActivity(), LoginRegisterActivity::class.java)
                    startActivity(intent)
                    requireActivity().finish()
                }
            }



        }

        binding.tvVersion.text = "Version ${BuildConfig.VERSION_CODE}"






        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null && currentUser.providerData.any { it.providerId == GoogleAuthProvider.PROVIDER_ID }) {
            // User is signed in using Google
            val googleSignInAccount = GoogleSignIn.getLastSignedInAccount(requireContext())
            val googleUserName = googleSignInAccount?.displayName
            binding.tvUserName.text = googleUserName ?: "User Name Not Found"
            Glide.with(requireView()).load(googleSignInAccount?.photoUrl)
                .error(ColorDrawable(Color.BLACK)).into(binding.imageUser)

            // Disable constraintProfile for Google Sign-In users
            binding.constraintProfile.isClickable = false
            binding.constraintProfile.isEnabled = false
            binding.arrow.visibility = View.GONE
        } else {
            // User is signed in using email/password or another method
            // Load the user profile information as before
            lifecycleScope.launchWhenStarted {
                viewModel.user.collectLatest {
                    when (it) {
                        is Resource.Loading -> {
                            binding.progressbarSettings.visibility = View.VISIBLE
                        }
                        is Resource.Success -> {
                            binding.progressbarSettings.visibility = View.GONE
                            Glide.with(requireView()).load(it.data!!.imagePath)
                                .error(ColorDrawable(Color.BLACK)).into(binding.imageUser)
                            binding.tvUserName.text = "${it.data.firstName} ${it.data.lastName}"
                        }
                        is Resource.Error -> {
                            Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                            binding.progressbarSettings.visibility = View.GONE
                        }
                        else -> Unit
                    }
                }
            }
        }
    }

    private fun checkUserSignInMethodAndStatus() {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            // Check if the user is signed in using Google
            if (currentUser.providerData.any { it.providerId == GoogleAuthProvider.PROVIDER_ID }) {
                // User is signed in using Google, check for "Status" and email in Firestore
                checkGoogleSignInUserInSellerRegistration(currentUser.email)
            } else {
                // User is signed in using email/password, check for "Status" and email in Firestore
                checkEmailPasswordSignInUserInSellerRegistration(currentUser.email)
            }
        }
    }





    private fun checkGoogleSignInUserInSellerRegistration(userEmail: String?) {
        val currentUser = FirebaseAuth.getInstance().currentUser


        if (currentUser != null) {
            val userEmail = currentUser.email

            if (userEmail != null) {
                val firestore = FirebaseFirestore.getInstance()
                val sellerRegistrationRef = firestore.collection("SellerRegistration")

                // Check if the user's email exists in the SellerRegistration collection and "Status" is "Active"
                sellerRegistrationRef
                    .whereEqualTo("Email", userEmail)
                    .whereEqualTo("Status", "Active")
                    .get()
                    .addOnSuccessListener { documents ->
                        if (!documents.isEmpty) {
                            // The user's email exists in the collection with "Status" set to "Active," so show the field
                            binding.linearselleroptions.visibility = View.VISIBLE
                            binding.linearselleroptions.setOnClickListener {
                                // Start your Java class directly using an Intent
                                val intent = Intent(context, selleroptions::class.java)
                                startActivity(intent)
                            }
                        } else {
                            // Either the user's email is not found or "Status" is not "Active," hide the field
                            binding.linearselleroptions.visibility = View.GONE
                        }
                    }
                    .addOnFailureListener { exception ->
                        // Handle errors here
                        Toast.makeText(
                            requireContext(),
                            "Failed to check email and Status: ${exception.localizedMessage}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            }
        }
    }

    private fun checkEmailPasswordSignInUserInSellerRegistration(userEmail: String?) {
        val currentUser = FirebaseAuth.getInstance().currentUser


        if (currentUser != null) {
            val userEmail = currentUser.email

            if (userEmail != null) {
                val firestore = FirebaseFirestore.getInstance()
                val sellerRegistrationRef = firestore.collection("SellerRegistration")

                // Check if the user's email exists in the SellerRegistration collection and "Status" is "Active"
                sellerRegistrationRef
                    .whereEqualTo("Email", userEmail)
                    .whereEqualTo("Status", "Active")
                    .get()
                    .addOnSuccessListener { documents ->
                        if (!documents.isEmpty) {
                            // The user's email exists in the collection with "Status" set to "Active," so show the field
                            binding.linearselleroptions.visibility = View.VISIBLE
                            binding.linearselleroptions.setOnClickListener {
                                // Start your Java class directly using an Intent
                                val intent = Intent(context, selleroptions::class.java)
                                startActivity(intent)
                            }
                        } else {
                            // Either the user's email is not found or "Status" is not "Active," hide the field
                            binding.linearselleroptions.visibility = View.GONE
                        }
                    }
                    .addOnFailureListener { exception ->
                        // Handle errors here
                        Toast.makeText(
                            requireContext(),
                            "Failed to check email and Status: ${exception.localizedMessage}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            }
        }
    }




    override fun onResume() {
        super.onResume()

        showBottomNavigationView()
    }
}











