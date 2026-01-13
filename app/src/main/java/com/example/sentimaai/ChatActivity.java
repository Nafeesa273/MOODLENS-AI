package com.example.sentimaai;

import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.ScrollView;
import androidx.annotation.NonNull;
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

        tvChatLogs = findViewById(R.id.tv_chat_logs);
        etUserInput = findViewById(R.id.et_user_input);
        chatScroll = findViewById(R.id.chat_scroll);
        Button btnSend = findViewById(R.id.btn_send_chat);

        // Gemini 2.5 Flash Model Name
        GenerativeModel gm = new GenerativeModel(
                "gemini-2.5-flash",
                "AIzaSyDP413k7A0v-Y6Lp97_6XG1_8XfL_v-CJv0"
        );
        model = GenerativeModelFutures.from(gm);

        btnSend.setOnClickListener(v -> {
            String message = etUserInput.getText().toString().trim();
            if (!message.isEmpty()) {
                String userHtml = "<div style='text-align:right;'><font color='#007BFF'><b>You:</b></font><br>" + message + "</div><br>";
                tvChatLogs.append(Html.fromHtml(userHtml, Html.FROM_HTML_MODE_LEGACY));
                etUserInput.setText("");
                scrollToBottom();
                getResponseFromAI(message);
            }
        });
    }

    private void getResponseFromAI(String query) {
        // MoodLens AI context
        String prompt = "You are MoodLens AI, using the latest Gemini 2.5 model. Answer kindly: " + query;
        Content content = new Content.Builder().addText(prompt).build();

        ListenableFuture<GenerateContentResponse> response = model.generateContent(content);

        Futures.addCallback(response, new FutureCallback<>() {
            @Override
            public void onSuccess(@NonNull GenerateContentResponse result) {
                runOnUiThread(() -> {
                    String aiResponse = result.getText();
                    if (aiResponse != null) {
                        String aiHtml = "<div style='text-align:left;'><font color='#F0C050'><b>MoodLens AI:</b></font><br>" + aiResponse + "</div><br><br>";
                        tvChatLogs.append(Html.fromHtml(aiHtml, Html.FROM_HTML_MODE_LEGACY));
                    }
                    scrollToBottom();
                });
            }

            @Override
            public void onFailure(@NonNull Throwable t) {
                runOnUiThread(() -> {
                    // Custom error message as you requested
                    String errorHtml = "<div style='text-align:left; color:red;'><b>Error:</b> Limit is exceeded or Internet is disconnected.</div><br>";
                    tvChatLogs.append(Html.fromHtml(errorHtml, Html.FROM_HTML_MODE_LEGACY));
                    scrollToBottom();
                });
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void scrollToBottom() {
        chatScroll.post(() -> chatScroll.fullScroll(View.FOCUS_DOWN));
    }
}