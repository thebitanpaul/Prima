package com.example.kelineyt;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

public class selleroptions extends AppCompatActivity {

    Button btnAddPrduct, btnTrackOrder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_selleroptions);

        btnAddPrduct = findViewById(R.id.btnAddProduct);
        btnTrackOrder = findViewById(R.id.btnTrackOrder);

        btnAddPrduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(selleroptions.this, addproduct.class);
                startActivity(intent);
                finish();
            }
        });

        btnTrackOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(selleroptions.this, trackorder.class);
                startActivity(intent);
                finish();
            }
        });
    }
}