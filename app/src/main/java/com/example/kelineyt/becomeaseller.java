package com.example.kelineyt;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import com.example.kelineyt.activities.ShoppingActivity;
import com.example.kelineyt.fragments.shopping.ProfileFragment;


public class becomeaseller extends AppCompatActivity {

    Button btnbecomeaseller;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_becomeaseller);


        btnbecomeaseller = findViewById(R.id.btnbecomeaseller);
        btnbecomeaseller.setOnClickListener(v -> {
            Intent intent = new Intent(becomeaseller.this, sellerregistration.class);
            startActivity(intent);
            finish();

        });
    }
}