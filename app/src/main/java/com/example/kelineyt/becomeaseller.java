package com.example.kelineyt;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.kelineyt.activities.ShoppingActivity;
import com.example.kelineyt.fragments.shopping.ProfileFragment;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;


public class becomeaseller extends AppCompatActivity {

    Button btnbecomeaseller;
    TextView tvRightAddressForShopping, tvQuality;
    public String authEmail;
    public String googleEmail;



    FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
    GoogleSignInAccount googleAcct;
    CollectionReference collectionReference = FirebaseFirestore.getInstance().collection("SellerRegistration");


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_becomeaseller);

        btnbecomeaseller = findViewById(R.id.btnbecomeaseller);
        tvRightAddressForShopping = findViewById(R.id.tvRightAddressForShopping);
        tvQuality = findViewById(R.id.tvQuality);


        FirebaseApp.initializeApp(this);

        //getting the email id of current firebase auth login user
        if (currentUser != null) {
            // Get the user's email address
            authEmail = currentUser.getEmail();
        } else {
            Toast.makeText(this, "No user logged in", Toast.LENGTH_SHORT).show();
        }

        googleAcct = GoogleSignIn.getLastSignedInAccount(this);
        if(googleAcct!=null){
            googleEmail = googleAcct.getEmail();
        }

        if(googleEmail!=null){
            Query query = collectionReference.whereEqualTo("Email", googleEmail);
            query.get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                @Override
                public void onComplete(@NonNull Task<QuerySnapshot> task) {
                    if (task.isSuccessful()){
                        for(QueryDocumentSnapshot document : task.getResult()){
                            tvRightAddressForShopping.setText("Your Seller Applicatiom\nIs Already Sent!");
                            tvQuality.setText("Please Wait For The\nConfirmation Email!");
                            btnbecomeaseller.setText("Continue Shopping");
                            btnbecomeaseller.setOnClickListener(v -> {
                                Intent intent = new Intent(becomeaseller.this, ShoppingActivity.class);
                                startActivity(intent);
                                finish();
                            });
                        }
                    }else {
                        Toast.makeText(becomeaseller.this, "Error getting documents: " + task.getException(), Toast.LENGTH_SHORT).show();
                    }
                }
            });

        }

        if (authEmail!=null){
            Query query = collectionReference.whereEqualTo("Email", authEmail);
            query.get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                @Override
                public void onComplete(@NonNull Task<QuerySnapshot> task) {
                    if (task.isSuccessful()){
                        for(QueryDocumentSnapshot document : task.getResult()){
                            tvRightAddressForShopping.setText("Your Seller Applicatiom\nIs Already Sent!");
                            tvQuality.setText("Please Wait For The\nConfirmation Email!");
                            btnbecomeaseller.setText("Continue Shopping");
                            btnbecomeaseller.setOnClickListener(v -> {
                                Intent intent = new Intent(becomeaseller.this, ShoppingActivity.class);
                                startActivity(intent);
                                finish();
                            });
                        }
                    }else {
                        Toast.makeText(becomeaseller.this, "Error getting documents: " + task.getException(), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }

            btnbecomeaseller.setOnClickListener(v -> {
                Intent intent = new Intent(becomeaseller.this, sellerregistration.class);
                startActivity(intent);
                finish();

            });


        //if the seller has already applied for a seller account, do this:



//        query.get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
//            @Override
//            public void onComplete(@NonNull Task<QuerySnapshot> task) {
//                if (task.isSuccessful()){
//                    for(QueryDocumentSnapshot document : task.getResult()){
//                        tvRightAddressForShopping.setText("Your Seller Applicatiom\nIs Already Sent!");
//                        tvQuality.setText("Please Wait For The\nConfirmation Email!");
//                        btnbecomeaseller.setText("Continue Shopping");
//                        btnbecomeaseller.setOnClickListener(v -> {
//                            Intent intent = new Intent(becomeaseller.this, ShoppingActivity.class);
//                            startActivity(intent);
//                            finish();
//                        });
//                    }
//                }else {
//                    Toast.makeText(becomeaseller.this, "Error getting documents: " + task.getException(), Toast.LENGTH_SHORT).show();
//                }
//            }
//        });

        //if the seller has not applied for a seller account, do this:

    }
}