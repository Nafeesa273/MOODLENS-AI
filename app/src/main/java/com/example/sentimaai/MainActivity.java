package com.example.sentimaai;

import android.content.Intent;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.widget.ImageButton;
import java.util.Locale;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private ImageButton btnImageDetection, btnInfo, btnHistory;
    private TextToSpeech tts;
    private static final String TAG = "MoodLensAI_Debug"; // Tag updated

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Mapping views from XML
        btnImageDetection = findViewById(R.id.btn_go_to_detection);
        btnInfo = findViewById(R.id.btn_info);
        btnHistory = findViewById(R.id.btn_go_to_history);

        // Voice Greeting setup
        setupVoiceGreeting();

        // 1. Scan Mood & Chat Click
        if (btnImageDetection != null) {
            btnImageDetection.setOnClickListener(v -> {
                Log.d(TAG, "Mood Detection Started");
                if (tts != null) {
                    // Message updated to reflect Chat focus
                    tts.speak("Opening scanner to analyze your mood and start our chat.", TextToSpeech.QUEUE_FLUSH, null, null);
                }
                try {
                    // Ensure ImageDetection class name is correct in your project
                    Intent intent = new Intent(MainActivity.this, ImageDetection.class);
                    startActivity(intent);
                } catch (Exception e) {
                    Log.e(TAG, "Activity not found: " + e.getMessage());
                }
            });
        }

        // 2. Info Button Listener
        if (btnInfo != null) {
            btnInfo.setOnClickListener(v -> {
                if (tts != null) tts.speak("Opening MoodLens Information", TextToSpeech.QUEUE_FLUSH, null, null);
                // Future: Intent to Instructions Activity
            });
        }

        // 3. History Button Listener
        if (btnHistory != null) {
            btnHistory.setOnClickListener(v -> {
                if (tts != null) tts.speak("Viewing your mood history log", TextToSpeech.QUEUE_FLUSH, null, null);
                // Future: Intent to History Activity
            });
        }
    }

    private void setupVoiceGreeting() {
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.US);
                // Welcome message updated to MoodLens AI
                tts.speak("Welcome to MoodLens A.I., your emotional companion.", TextToSpeech.QUEUE_FLUSH, null, null);
            }
        });
    }

    @Override
    protected void onDestroy() {
        // Cleaning up TTS memory
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}