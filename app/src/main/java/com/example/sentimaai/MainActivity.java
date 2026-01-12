package com.example.sentimaai;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private ImageButton btnImageDetection, btnInfo, btnHistory;
    private static final String TAG = "MoodLensAI_Debug";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnImageDetection = findViewById(R.id.btn_go_to_detection);
        btnInfo = findViewById(R.id.btn_info);
        btnHistory = findViewById(R.id.btn_go_to_history);

        // Navigation for Scan
        btnImageDetection.setOnClickListener(v -> navigate(ImageDetection.class));

        // Navigation for Info
        btnInfo.setOnClickListener(v -> navigate(InfoActivity.class));

        // Navigation for History
        btnHistory.setOnClickListener(v -> navigate(HistoryActivity.class));
    }

    private void navigate(Class<?> targetActivity) {
        try {
            Intent intent = new Intent(MainActivity.this, targetActivity);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        } catch (Exception e) {
            Log.e(TAG, "Error: " + e.getMessage());
        }
    }
}