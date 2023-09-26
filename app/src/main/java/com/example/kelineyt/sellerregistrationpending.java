package com.example.kelineyt;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import com.example.kelineyt.activities.ShoppingActivity;

public class sellerregistrationpending extends AppCompatActivity {

    Button btncontinue;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sellerregistrationpending);

        btncontinue = findViewById(R.id.btncontinue);
        btncontinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to kotlin activity
                Intent intent = new Intent(sellerregistrationpending.this, ShoppingActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }
}