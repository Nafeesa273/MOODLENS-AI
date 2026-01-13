package com.example.sentimaai;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class HistoryActivity extends AppCompatActivity {

    private TextView tvHistory;
    private Button btnClear;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // XML IDs Check karein (Agar tv_history_logs red hai to usey tv_history_content kar dein)
        tvHistory = findViewById(R.id.tv_history_logs);
        btnClear = findViewById(R.id.btn_clear_history);

        // History Load Karein
        loadHistory();

        // Clear button ka action
        if (btnClear != null) {
            btnClear.setOnClickListener(v -> {
                // ImageDetection wala same preference name use karein
                SharedPreferences prefs = getSharedPreferences("MoodLensHistory", MODE_PRIVATE);
                prefs.edit().remove("history_list").apply();

                tvHistory.setText("No history available yet.");
                Toast.makeText(this, "Logs Cleared", Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void loadHistory() {
        // Preference name "MoodLensHistory" hona chahiye jo ImageDetection mein hai
        SharedPreferences prefs = getSharedPreferences("MoodLensHistory", MODE_PRIVATE);

        // Key "history_list" honi chahiye
        String fullHistory = prefs.getString("history_list", "No history available yet.");

        if (tvHistory != null) {
            tvHistory.setText(fullHistory);
        }
    }
}