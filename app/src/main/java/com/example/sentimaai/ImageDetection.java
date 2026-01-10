package com.example.sentimaai;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import org.tensorflow.lite.Interpreter;
import java.io.FileInputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.Locale;

public class ImageDetection extends AppCompatActivity {

    private ImageView ivCapturedImage;
    private TextView tvImageResult, tvAccuracy, tvAIFeedback;
    private AppCompatButton btnPickImage, btnBackToMain; // btnStartChat ko replace kiya btnBackToMain se
    private Interpreter tflite;
    private TextToSpeech tts;
    private static final int PICK_IMAGE = 100;

    private final String[] emotions = {"Angry", "Disgust", "Fear", "Happy", "Sad", "Surprise", "Neutral"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_detection);

        // ID mapping
        ivCapturedImage = findViewById(R.id.iv_captured_image);
        tvImageResult = findViewById(R.id.tv_image_result);
        tvAccuracy = findViewById(R.id.tv_accuracy);
        tvAIFeedback = findViewById(R.id.tv_music_info);
        btnPickImage = findViewById(R.id.btn_pick_image);
        btnBackToMain = findViewById(R.id.btn_view_analysis); // XML mein iski ID btn_view_analysis hai

        // Button text update
        btnBackToMain.setText("Done & Back");
        btnBackToMain.setVisibility(View.GONE); // Scan se pehle hidden

        // TTS setup
        tts = new TextToSpeech(this, status -> {
            if (status != TextToSpeech.ERROR) {
                tts.setLanguage(Locale.US);
            }
        });

        // Model loading
        try {
            tflite = new Interpreter(loadModelFile());
        } catch (Exception e) {
            e.printStackTrace();
        }

        btnPickImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, PICK_IMAGE);
        });

        // Back to Main logic (No ChatActivity needed)
        btnBackToMain.setOnClickListener(v -> {
            finish(); // Activity band karke wapis Main screen par le jayega
        });
    }

    private MappedByteBuffer loadModelFile() throws Exception {
        FileInputStream fileInputStream = new FileInputStream(getAssets().openFd("emotion_model.tflite").getFileDescriptor());
        FileChannel fileChannel = fileInputStream.getChannel();
        long startOffset = getAssets().openFd("emotion_model.tflite").getStartOffset();
        long declaredLength = getAssets().openFd("emotion_model.tflite").getDeclaredLength();
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), uri);
                ivCapturedImage.setImageBitmap(bitmap);
                runInference(bitmap);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void runInference(Bitmap bitmap) {
        if (tflite == null) return;

        // Image preprocessing
        Bitmap scaledBitmap = Bitmap.createScaledBitmap(bitmap, 48, 48, true);
        ByteBuffer inputBuffer = ByteBuffer.allocateDirect(4 * 48 * 48 * 1);
        inputBuffer.order(ByteOrder.nativeOrder());

        int[] intValues = new int[48 * 48];
        scaledBitmap.getPixels(intValues, 0, 48, 0, 0, 48, 48);

        for (int pixelValue : intValues) {
            int r = (pixelValue >> 16) & 0xFF;
            int g = (pixelValue >> 8) & 0xFF;
            int b = pixelValue & 0xFF;
            float gray = (0.299f * r + 0.587f * g + 0.114f * b);
            inputBuffer.putFloat(gray / 255.0f);
        }

        float[][] output = new float[1][7];
        tflite.run(inputBuffer, output);

        int maxIdx = 0;
        float maxConfidence = -1f;
        for (int i = 0; i < 7; i++) {
            if (output[0][i] > maxConfidence) {
                maxConfidence = output[0][i];
                maxIdx = i;
            }
        }

        String resultEmotion = emotions[maxIdx];
        String aiAdvice = getAIFeedback(resultEmotion);

        // UI Update
        tvImageResult.setText("Mood: " + resultEmotion);
        tvAccuracy.setText(String.format("Confidence: %.1f%%", maxConfidence * 100));
        tvAIFeedback.setText(aiAdvice);

        // Voice
        if (tts != null) {
            tts.speak("I detect that you are feeling " + resultEmotion, TextToSpeech.QUEUE_FLUSH, null, null);
        }

        btnBackToMain.setVisibility(View.VISIBLE);
    }

    private String getAIFeedback(String emotion) {
        switch (emotion) {
            case "Happy": return "Your energy is contagious! Stay positive.";
            case "Sad": return "It's okay to feel this way. I'm here for you.";
            case "Angry": return "Take a deep breath. Peace starts with a calm mind.";
            case "Surprise": return "Wow! Life is full of unexpected moments.";
            case "Fear": return "Stay brave. You have the strength to face anything.";
            case "Disgust": return "Try to shift your focus to something you appreciate.";
            default: return "You seem balanced. Have a peaceful day!";
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}