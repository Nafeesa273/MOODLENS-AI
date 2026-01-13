package com.example.sentimaai;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import org.tensorflow.lite.Interpreter;
import java.io.FileInputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ImageDetection extends AppCompatActivity {

    private ImageView ivCapturedImage;
    private TextView tvImageResult, tvAccuracy, tvAIFeedback;
    private MaterialButton btnPickImage, btnChatAi;
    private Interpreter tflite;
    private TextToSpeech tts;
    private static final int PICK_IMAGE = 100;
    private static final int CAPTURE_IMAGE = 101;
    private static final int CAMERA_PERMISSION_CODE = 102;

    private final String[] emotions = {"Angry", "Disgust", "Fear", "Happy", "Sad", "Surprise", "Neutral"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_detection);

        ivCapturedImage = findViewById(R.id.iv_captured_image);
        tvImageResult = findViewById(R.id.tv_image_result);
        tvAccuracy = findViewById(R.id.tv_accuracy);
        tvAIFeedback = findViewById(R.id.tv_music_info);
        btnPickImage = findViewById(R.id.btn_pick_image);
        btnChatAi = findViewById(R.id.btn_chat_ai);

        btnChatAi.setVisibility(View.GONE);

        tts = new TextToSpeech(this, status -> {
            if (status != TextToSpeech.ERROR) {
                tts.setLanguage(Locale.US);
            }
        });

        try {
            tflite = new Interpreter(loadModelFile());
        } catch (Exception e) {
            Log.e("TFLite", "Error loading model", e);
        }

        View.OnClickListener showMenu = v -> showBottomOptions();
        btnPickImage.setOnClickListener(showMenu);
        tvImageResult.setOnClickListener(showMenu);

        btnChatAi.setOnClickListener(v -> {
            Intent intent = new Intent(ImageDetection.this, ChatActivity.class);
            intent.putExtra("detected_mood", tvImageResult.getText().toString());
            startActivity(intent);
        });
    }

    private void showBottomOptions() {
        BottomSheetDialog bottomSheet = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.layout_bottom_picker, null);

        // Camera Option with Permission Check
        view.findViewById(R.id.ln_camera).setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_CODE);
            }
            bottomSheet.dismiss();
        });

        // Gallery Option
        view.findViewById(R.id.ln_gallery).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, PICK_IMAGE);
            bottomSheet.dismiss();
        });

        bottomSheet.setContentView(view);
        bottomSheet.show();
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, CAPTURE_IMAGE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Camera Permission Denied", Toast.LENGTH_SHORT).show();
            }
        }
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
            try {
                Bitmap bitmap = null;
                if (requestCode == PICK_IMAGE) {
                    Uri uri = data.getData();
                    bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), uri);
                } else if (requestCode == CAPTURE_IMAGE) {
                    if (data.getExtras() != null) {
                        bitmap = (Bitmap) data.getExtras().get("data");
                    }
                }

                if (bitmap != null) {
                    ivCapturedImage.setImageBitmap(bitmap);
                    runInference(bitmap);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void runInference(Bitmap bitmap) {
        if (tflite == null) return;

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
        String suggestion = getAIFeedback(resultEmotion);

        tvImageResult.setText(resultEmotion);
        tvAccuracy.setText(String.format("Confidence: %.1f%%", maxConfidence * 100));
        tvAIFeedback.setText(suggestion);
        btnChatAi.setVisibility(View.VISIBLE);

        saveMoodToHistory(resultEmotion);

        if (tts != null) {
            String speechText = "I detect that you are feeling " + resultEmotion + ". " + suggestion;
            tts.speak(speechText, TextToSpeech.QUEUE_FLUSH, null, null);
        }
    }

    private void saveMoodToHistory(String emotion) {
        SharedPreferences pref = getSharedPreferences("MoodLensHistory", MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        String timestamp = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(new Date());
        String oldHistory = pref.getString("history_list", "");
        String newEntry = "Mood: " + emotion + " | " + timestamp + "\n---\n";
        editor.putString("history_list", newEntry + oldHistory);
        editor.apply();
    }

    private String getAIFeedback(String emotion) {
        switch (emotion) {
            case "Happy": return "That's wonderful! Keep that smile glowing.";
            case "Sad": return "I'm sorry you're feeling down. I'm here to listen.";
            case "Angry": return "Take a deep breath. Let's find some calm together.";
            case "Fear": return "You are safe. Focus on your breathing.";
            case "Neutral": return "A calm mind is a powerful one. How can I help today?";
            case "Surprise": return "Wow! That's a big reaction. Hope it's a good one!";
            default: return "I'm here for you through every emotion.";
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        if (tflite != null) { tflite.close(); }
        super.onDestroy();
    }
}