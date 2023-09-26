package com.example.kelineyt;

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
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.kelineyt.activities.ShoppingActivity;
import com.example.kelineyt.fragments.shopping.ProfileFragment;

import java.util.Properties;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;


public class sellerregistration extends AppCompatActivity {

    EditText fullname, phone, email, producttype;
    Button btnregister;
    AsyncTask mytask;
    public Session session;
    public String username;
    public String password;
    public String subject;
    public String messageToSend;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sellerregistration);

        fullname = findViewById(R.id.fullname);
        phone = findViewById(R.id.phone);
        email = findViewById(R.id.email);
        producttype = findViewById(R.id.producttype);
        btnregister = findViewById(R.id.btnregister);


        btnregister.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {



                username = "primaappbusiness@gmail.com";
                password = "qhgsvailjgvkjdnq";

                String messageToSendone = fullname.getText().toString();
                String messageToSendtwo = phone.getText().toString();
                String messageToSendthree = email.getText().toString();
                String messageToSendfour = producttype.getText().toString();

                StringBuilder all = new StringBuilder();
                all.append("Hi Bitan Sir, I'm "+messageToSendone);
                all.append(", my phone no is: "+messageToSendtwo);
                all.append(", my email id is: "+messageToSendthree);
                all.append(", and I want to sell my product category: "+messageToSendfour+", on your platform, that is Prima app. Please accept my request.");
                messageToSend = all.toString();


                subject = "Business Registration Request";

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