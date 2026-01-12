package com.example.sentimaai;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

/**
 * InfoActivity displays the technical specifications of MoodLens AI,
 * including details about the FER-2013 dataset and Gemini 2.5 integration.
 */
public class InfoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Linking the Java code to your XML layout file
        setContentView(R.layout.activity_info);

        // Initialize the Close/Back button
        Button btnBack = findViewById(R.id.btn_back_main);

        // Setting the click listener to return to the MainActivity
        btnBack.setOnClickListener(v -> {
            // finish() simply closes this activity and takes the user back
            finish();
        });
    }
}