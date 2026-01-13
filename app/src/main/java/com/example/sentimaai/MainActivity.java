package com.example.sentimaai;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private ImageButton btnImageDetection, btnInfo, btnHistory, btnChat;
    private static final String TAG = "MoodLensAI_Debug";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // XML IDs link karna (Aapki XML ke mutabiq IDs fix kar di hain)
        btnImageDetection = findViewById(R.id.btn_go_to_detection);
        btnInfo = findViewById(R.id.btn_info);
        btnHistory = findViewById(R.id.btn_go_to_history);
        btnChat = findViewById(R.id.btn_direct_chat); // Ab error khatam ho jayega!

        // Navigation logic
        if (btnImageDetection != null) {
            btnImageDetection.setOnClickListener(v -> navigate(ImageDetection.class));
        }

        if (btnInfo != null) {
            btnInfo.setOnClickListener(v -> navigate(InfoActivity.class));
        }

        if (btnHistory != null) {
            btnHistory.setOnClickListener(v -> navigate(HistoryActivity.class));
        }

        if (btnChat != null) {
            btnChat.setOnClickListener(v -> navigate(ChatActivity.class));
        }
    }

    private void navigate(Class<?> targetActivity) {
        try {
            Intent intent = new Intent(MainActivity.this, targetActivity);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        } catch (Exception e) {
            Log.e(TAG, "Navigation Error: " + e.getMessage());
        }
    }
}