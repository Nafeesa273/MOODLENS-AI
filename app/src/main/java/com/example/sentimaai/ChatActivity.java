package com.example.sentimaai;

import android.content.Intent;
import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.ScrollView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.ai.client.generativeai.GenerativeModel;
import com.google.ai.client.generativeai.java.GenerativeModelFutures;
import com.google.ai.client.generativeai.type.Content;
import com.google.ai.client.generativeai.type.GenerateContentResponse;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;

public class ChatActivity extends AppCompatActivity {

    private TextView tvChatLogs;
    private EditText etUserInput;
    private ScrollView chatScroll;
    private GenerativeModelFutures model;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        // Initialize UI components
        tvChatLogs = findViewById(R.id.tv_chat_logs);
        etUserInput = findViewById(R.id.et_user_input);
        chatScroll = findViewById(R.id.chat_scroll);
        Button btnSend = findViewById(R.id.btn_send_chat);

        // Initialize Gemini AI Model
        GenerativeModel gm = new GenerativeModel(
                "gemini-1.5-flash",
                "AIzaSyCluj9BgoNNFu1DGCYEQRRhAMgwlAhAjGcCyQA"
        );
        model = GenerativeModelFutures.from(gm);

        btnSend.setOnClickListener(v -> {
            String message = etUserInput.getText().toString().trim();
            if (!message.isEmpty()) {
                // User message: Right Aligned with Blue color
                String userHtml = "<div style='text-align:right;'><font color='#007BFF'><b>You:</b></font><br>" + message + "</div><br>";
                tvChatLogs.append(Html.fromHtml(userHtml, Html.FROM_HTML_MODE_LEGACY));

                etUserInput.setText("");
                scrollToBottom();
                getResponseFromAI(message);
            }
        });
    }

    private void getResponseFromAI(String query) {
        // System instruction for MoodLens AI
        String prompt = "You are MoodLens AI, an empathetic assistant. User says: " + query;

        Content content = new Content.Builder()
                .addText(prompt)
                .build();

        ListenableFuture<GenerateContentResponse> response = model.generateContent(content);

        Futures.addCallback(response, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                runOnUiThread(() -> {
                    String aiResponse = result.getText();
                    if (aiResponse != null) {
                        // AI Response: Left Aligned with Golden color
                        String aiHtml = "<div style='text-align:left;'><font color='#F0C050'><b>MoodLens AI:</b></font><br>" + aiResponse + "</div><br><br>";
                        tvChatLogs.append(Html.fromHtml(aiHtml, Html.FROM_HTML_MODE_LEGACY));
                    }
                    scrollToBottom();
                });
            }

            @Override
            public void onFailure(Throwable t) {
                runOnUiThread(() -> {
                    String error = t.getMessage();
                    String displayError = (error != null && error.contains("quota"))
                            ? "Daily limit reached. Please wait a moment."
                            : "Connection error! Please check your VPN/Internet.";

                    tvChatLogs.append(Html.fromHtml("<div style='text-align:left; color:red;'><b>Error:</b> " + displayError + "</div><br>", Html.FROM_HTML_MODE_LEGACY));
                    scrollToBottom();
                });
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void scrollToBottom() {
        chatScroll.post(() -> chatScroll.fullScroll(View.FOCUS_DOWN));
    }
}