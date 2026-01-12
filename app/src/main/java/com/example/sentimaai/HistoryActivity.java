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

        tvHistory = findViewById(R.id.tv_history_logs);
        btnClear = findViewById(R.id.btn_clear_history);

        // History Load Karein
        loadHistory();

        // Clear button ka action
        btnClear.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("MoodLensPrefs", MODE_PRIVATE);
            prefs.edit().remove("chat_history").apply();

            // Strings.xml se "No History" wala text dikhana
            tvHistory.setText(getString(R.string.text_no_history));
            Toast.makeText(this, "Logs Cleared", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadHistory() {
        SharedPreferences prefs = getSharedPreferences("MoodLensPrefs", MODE_PRIVATE);
        // Default text strings.xml se uthaya
        String fullHistory = prefs.getString("chat_history", getString(R.string.text_no_history));
        tvHistory.setText(fullHistory);
    }
}