
**# 🎭 MoodLens AI 📷

### **AI-Powered Emotion Detection Android Application**

**MoodLens AI** is a professional Android application developed to analyze facial expressions and detect human emotions. This project demonstrates the integration of **Deep Learning** models within a mobile environment using **TensorFlow Lite**. It focuses on mental well-being by providing users with an interactive way to track their emotional state.

---

## ✨ Key Features

* **AI Analysis**: Real-time emotion recognition (Happy, Sad, Angry, etc.) from camera or gallery.
* **Modern UI**: Premium dark-themed responsive design with gold accents and smooth Activity transitions.
* **AI Chat Interaction**: A dedicated chat feature to interact with the AI based on your detected mood.
* **User Guidelines**: Detailed instructions for optimal detection results (lighting, face alignment).
* **History Log**: Securely view and manage a database of past detection records with timestamps.
* **Voice Feedback**: Integrated Text-to-Speech (TTS) for an interactive and accessible experience.

---

## 🛠 Tech Stack & Dependencies

* **Language**: Java & XML
* **AI Framework**: TensorFlow Lite (CNN Model)
* **IDE**: Android Studio Ladybug
* **Database**: SharedPreferences (Local Storage)
* **Key Libraries**:
* `org.tensorflow:tensorflow-lite`: For model inference.
* `com.google.android.material:material`: For modern UI components.
* `androidx.cardview:cardview`: For the sleek circular and boxed layouts.



---

## 📂 Project Structure

### ☕ Logic (Java Classes)

* **SplashActivity.java**: Branding and initial app loading.
* **MainActivity.java**: Central dashboard for navigation.
* **InfoActivity.java**: Detailed guidelines for lighting and face alignment.
* **ImageDetection.java**: Core engine handling camera input and TFLite model processing.
* **ChatActivity.java**: AI companion interface for mood-based interaction.
* **HistoryActivity.java**: Manages the local database of past scans.

### 🎨 Design & Assets

* **assets/emotion_model.tflite**: The Deep Learning model for emotion classification.
* **assets/labels.txt**: Contains the classification categories (Angry, Happy, etc.).
* **res/layout/**: Optimized XML layouts (Compact Circle UI, Result Badges).
* **res/drawable/**: Custom gradients (`splash_bg`), outlines, and premium icons.

---

## 🔍 How it Works (Architecture)

1. **Input**: User captures an image or selects one from the gallery.
2. **Preprocessing**: Image is converted to Grayscale and resized to  pixels.
3. **Inference**: The TFLite model analyzes the pixel data to predict the emotion.
4. **Output**: Results are displayed with a confidence percentage and saved to the History log.

---

## 🚀 How to Run

1. **Clone** this repository: `git clone https://github.com/Nafeesa273/MoodLens-AI.git`
2. **Open** in Android Studio Ladybug.
3. **Sync**: Allow Gradle to download dependencies.
4. **Assets**: Ensure `emotion_model.tflite` is in the `app/src/main/assets` folder.
5. **Run**: Use an Android device or Emulator (API 24+).

---

## 👩‍💻 Developed By

**Nafeesa Haroon** *Semester Project for Mobile Application Development Course.***

