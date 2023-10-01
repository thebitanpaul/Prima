package com.example.kelineyt;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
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
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;


public class sellerregistration extends AppCompatActivity {

    EditText fullname, phone, email, producttype, businessname;
    Button btnregister;
    AsyncTask mytask;
    public Session session;
    public String username;
    public String password;
    public String subject;
    public String messageToSend;
    public String documentId;
    public String googleEmail;
    public String authEmail;
    FirebaseFirestore fstore;
    GoogleSignInAccount googleAcct;
    public String[] producttypeoptions = {"Clothing", "Jewellery", "HomeAccessories"};
    public String itemproduct;
    ArrayAdapter<String> adapterItems;
    AutoCompleteTextView autoCompleteTextViewProducts;
    FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sellerregistration);

        FirebaseApp.initializeApp(this);

        fstore = FirebaseFirestore.getInstance();
        fullname = findViewById(R.id.fullname);
        phone = findViewById(R.id.phone);
        email = findViewById(R.id.email);
        autoCompleteTextViewProducts = findViewById(R.id.producttype);
        businessname = findViewById(R.id.businessname);
        btnregister = findViewById(R.id.btnregister);

        //selecting product type
        adapterItems = new ArrayAdapter<String>(this, R.layout.list_item,producttypeoptions);
        autoCompleteTextViewProducts.setAdapter(adapterItems);
        autoCompleteTextViewProducts.setOnItemClickListener(new AdapterView.OnItemClickListener(){
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                itemproduct = adapterView.getItemAtPosition(i).toString();
            }

        });

        googleAcct = GoogleSignIn.getLastSignedInAccount(this);

        if(googleAcct!=null){
            googleEmail = googleAcct.getEmail();
            email.setText(googleEmail);
        }
        if (currentUser != null) {
            // Get the user's email address
            authEmail = currentUser.getEmail();
            email.setText(authEmail);
        }

        btnregister.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {



                username = "primaappbusiness@gmail.com";
                password = getString(R.string.emailPassword);

                String messageToSendone = fullname.getText().toString();
                String messageToSendtwo = phone.getText().toString();
                String messageToSendthree = email.getText().toString();
                String messageToSendfour = itemproduct;
                String messageToSendfive = businessname.getText().toString();

                if (TextUtils.isEmpty(messageToSendone)){
                    fullname.setError("Please enter your full name!");
                    return;
                }
                if (TextUtils.isEmpty(messageToSendtwo)){
                    phone.setError("Please enter your contact no!");
                    return;
                }
                if (messageToSendtwo.length() < 10) {
                    phone.setError("Please enter valid contact no.!");
                    return;
                }
                if (messageToSendtwo.length() > 10) {
                    phone.setError("Please enter valid contact no.!");
                    return;
                }
                if (TextUtils.isEmpty(messageToSendthree)) {
                    email.setError("Please enter your business mail ID!");
                    return;
                }
                if (!messageToSendthree.contains("@gmail.com") && !messageToSendthree.contains("@")
                        && !messageToSendthree.contains("@GMAIL.COM")){
                    email.setError("Please enter your correct business mail ID!");
                    return;
                }
                if (TextUtils.isEmpty(messageToSendfour)){
                    producttype.setError("Please enter your product category!");
                    return;
                }
                if (TextUtils.isEmpty(messageToSendfive)){
                    businessname.setError("Please enter your business name!");
                    return;
                }

                //For firestore
                Map<String,Object> seller = new HashMap<>();
                seller.put("Full Name",messageToSendone);
                seller.put("Phone",messageToSendtwo);
                seller.put("Email",messageToSendthree);
                seller.put("Product Type",messageToSendfour);
                seller.put("Business Name",messageToSendfive);
                seller.put("Status","Pending");

                String uniqueIdGenerator = UUID.randomUUID().toString();


                StringBuilder documentIdGenerator = new StringBuilder();
                documentIdGenerator.append(messageToSendone);
                documentIdGenerator.append(" - "+uniqueIdGenerator);
                documentId = documentIdGenerator.toString();
                fstore.collection("SellerRegistration").document(documentId).set(seller).addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(sellerregistration.this, "Credentials Saved, Sending mail to Bitan Paul.", Toast.LENGTH_LONG).show();

                        }
                    }
                });

                //For mail sending
                StringBuilder all = new StringBuilder();
                all.append("Hi Bitan Sir, I'm "+messageToSendone);
                all.append(", my phone no is: "+messageToSendtwo);
                all.append(", my email id is: "+messageToSendthree);
                all.append(", my business name is: "+messageToSendfive);
                all.append(", and I want to sell my product category: "+messageToSendfour+", on your platform, that is Prima app. Please accept my request.");
                messageToSend = all.toString();


                subject = "Business Registration Request";

                //Caling the Asynctask class to execute and send mail
                mytask = new MyTask().execute();

            }
        });


    }



    private class MyTask extends AsyncTask<Void, Void, String> {
        ProgressDialog dialogue;
        Context context;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            dialogue = new ProgressDialog(sellerregistration.this);
            dialogue.setTitle("Processing");
            dialogue.setMessage("Setting your business to the global launchpad...");
            dialogue.setIndeterminate(true);
            dialogue.setCancelable(false);
            dialogue.show();
        }

        @Override
        protected String doInBackground(Void... params) {


            context = sellerregistration.this;

            ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

            Properties properties = new Properties();
            properties.put("mail.smtp.auth", "true");
            properties.put("mail.smtp.starttls.enable", "true");
            properties.put("mail.smtp.host", "smtp.gmail.com");
            properties.put("mail.smtp.port", "587");
            properties.put("mail.smtp.socketFactory.port", "587");
            properties.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");


            Session session = Session.getInstance(properties,
                    new javax.mail.Authenticator() {
                        @Override
                        protected PasswordAuthentication getPasswordAuthentication() {
                            return new PasswordAuthentication(username, password);
                        }
                    });

            try {
                NetworkInfo networkInfo = connectivityManager.getActiveNetworkInfo();

                if (networkInfo != null && networkInfo.isConnected()) {
                    Message message = new MimeMessage(session);
                    message.setFrom(new InternetAddress(username));
                    message.setRecipients(Message.RecipientType.TO,
                            InternetAddress.parse("thebitanpaul@gmail.com"));
                    message.setSubject(subject);
                    message.setText(messageToSend);
                    Transport.send(message);

                } else {
                    return "";
                }
            } catch (MessagingException e) {
                e.printStackTrace();
                return "Error";
            }
            return "Prima App";
        }

        @Override
        protected void onPostExecute(String e) {
            if (e.length() > 0) {
                if (dialogue.isShowing()) {
                    dialogue.dismiss();
                }
                fullname.getText().clear();
                phone.getText().clear();
                email.getText().clear();
                producttype.getText().clear();
                // Handle UI updates and show a success message
                Toast.makeText(sellerregistration.this, "Your registration is sent for review!", Toast.LENGTH_LONG).show();

                // Navigate to java activity
                Intent intent = new Intent(sellerregistration.this, sellerregistrationpending.class);
                startActivity(intent);
                finish();


            } else {
                if (dialogue.isShowing()) {
                    dialogue.dismiss();
                }
                // Handle UI updates and show an error message
                Toast.makeText(sellerregistration.this, "Internet connection lost, please try again...", Toast.LENGTH_LONG).show();
            }
        }
    }




}