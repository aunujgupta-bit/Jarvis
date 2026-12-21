package com.jarvis.ai;

import android.app.Activity;
import android.provider.AlarmClock;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.RecognitionListener;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private TextView status, transcript, answer;
    private Button listenButton, languageButton;
    private TextToSpeech tts;
    private SpeechRecognizer recognizer;
    private AudioManager audio;
    private CameraManager camera;
    private String cameraId;
    private boolean torchOn = false;
    private boolean hindiMode = false;
    private boolean ttsReady = false;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        audio = (AudioManager) getSystemService(AUDIO_SERVICE);
        camera = (CameraManager) getSystemService(CAMERA_SERVICE);
        buildInterface();
        setupTts();
        findFlashCamera();

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO,
                    Manifest.permission.CAMERA}, 10);
        }
    }

    private void buildInterface() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(28, 38, 28, 28);
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        page.setBackgroundColor(Color.rgb(5, 13, 29));

        TextView title = new TextView(this);
        title.setText("J.A.R.V.I.S");
        title.setTextColor(Color.rgb(0, 220, 255));
        title.setTextSize(32);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        page.addView(title, matchWrap());

        TextView subtitle = new TextView(this);
        subtitle.setText("PERSONAL VOICE ASSISTANT");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(11);
        subtitle.setGravity(Gravity.CENTER);
        page.addView(subtitle, matchWrap());

        status = makeText("SYSTEM READY", 14, Color.rgb(0, 255, 170));
        status.setPadding(0, 34, 0, 18);
        page.addView(status, matchWrap());

        TextView orb = makeText("◉", 76, Color.rgb(0, 190, 255));
        orb.setGravity(Gravity.CENTER);
        page.addView(orb, matchWrap());

        transcript = makeText("You: Say a command", 16, Color.WHITE);
        transcript.setPadding(0, 26, 0, 10);
        page.addView(transcript, matchWrap());

        answer = makeText("JARVIS: Hello. How can I help?", 17, Color.rgb(190, 225, 245));
        answer.setPadding(0, 10, 0, 25);
        page.addView(answer, matchWrap());

        listenButton = new Button(this);
        listenButton.setText("🎙  TAP TO SPEAK");
        listenButton.setOnClickListener(v -> startListening());
        page.addView(listenButton, matchWrap());

        languageButton = new Button(this);
        languageButton.setText("Language: English (India) — tap for Hindi");
        languageButton.setOnClickListener(v -> {
            hindiMode = !hindiMode;
            languageButton.setText(hindiMode
                    ? "Language: Hindi — tap for English"
                    : "Language: English (India) — tap for Hindi");
            say(hindiMode ? "हिंदी भाषा चुनी गई।" : "English selected.");
        });
        page.addView(languageButton, matchWrap());

        TextView note = makeText(
            "Try: Open YouTube • Torch on • Volume up • Set alarm • Search cats • What time is it?",
            12, Color.LTGRAY);
        note.setPadding(0, 24, 0, 0);
        page.addView(note, matchWrap());

        setContentView(page);
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private TextView makeText(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private void setupTts() {
        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                int languageResult = tts.setLanguage(
                        hindiMode ? new Locale("hi", "IN") : new Locale("en", "IN"));
                ttsReady = languageResult != TextToSpeech.LANG_MISSING_DATA
                        && languageResult != TextToSpeech.LANG_NOT_SUPPORTED;
            }
        });
    }

    private void say(String message) {
        answer.setText("JARVIS: " + message);
        if (tts != null && ttsReady) {
            tts.setLanguage(hindiMode ? new Locale("hi", "IN") : new Locale("en", "IN"));
            tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply");
        }
    }

    private void startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            say("Speech recognition is not available on this phone.");
            return;
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 10);
            say("Please allow microphone permission, then try again.");
            return;
        }
        if (recognizer != null) recognizer.destroy();
        recognizer = SpeechRecognizer.createSpeechRecognizer(this);
        recognizer.setRecognitionListener(new RecognitionListener() {
            @Override public void onReadyForSpeech(Bundle params) {
                status.setText("LISTENING...");
            }
            @Override public void onBeginningOfSpeech() {}
            @Override public void onRmsChanged(float rmsdB) {}
            @Override public void onBufferReceived(byte[] buffer) {}
            @Override public void onEndOfSpeech() { status.setText("PROCESSING..."); }
            @Override public void onError(int error) {
                status.setText("READY");
                say("I couldn't hear that. Please try again.");
            }
            @Override public void onResults(Bundle results) {
                ArrayList<String> list = results.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION);
                status.setText("COMMAND RECEIVED");
                if (list != null && !list.isEmpty()) {
                    String command = list.get(0);
                    transcript.setText("You: " + command);
                    runCommand(command.toLowerCase(Locale.ROOT));
                }
            }
            @Override public void onPartialResults(Bundle partialResults) {}
            @Override public void onEvent(int eventType, Bundle params) {}
        });

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE,
                hindiMode ? "hi-IN" : "en-IN");
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3);
        recognizer.startListening(intent);
    }

    private void runCommand(String c) {
        if (has(c, "torch on", "flashlight on", "टॉर्च चालू", "torch chalu")) {
            setTorch(true);
        } else if (has(c, "torch off", "flashlight off", "टॉर्च बंद", "torch band")) {
            setTorch(false);
        } else if (has(c, "youtube", "यूट्यूब")) {
            openPackage("com.google.android.youtube", "YouTube");
        } else if (has(c, "whatsapp", "व्हाट्सएप")) {
            openPackage("com.whatsapp", "WhatsApp");
        } else if (has(c, "settings", "सेटिंग")) {
            launch(new Intent(android.provider.Settings.ACTION_SETTINGS), "Opening Settings.");
        } else if (has(c, "wifi", "वाईफाई")) {
            launch(new Intent(android.provider.Settings.ACTION_WIFI_SETTINGS), "Opening Wi-Fi settings.");
        } else if (has(c, "bluetooth")) {
            launch(new Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS), "Opening Bluetooth settings.");
        } else if (has(c, "volume up", "increase volume", "आवाज़ बढ़ाओ", "volume badhao")) {
            audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, 0);
            say("Volume increased.");
        } else if (has(c, "volume down", "decrease volume", "आवाज़ कम", "volume kam")) {
            audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, 0);
            say("Volume decreased.");
        } else if (has(c, "set alarm", "alarm", "अलार्म")) {
            Intent i = new Intent(AlarmClock.ACTION_SET_ALARM);
            i.putExtra(AlarmClock.EXTRA_HOUR, 6);
            i.putExtra(AlarmClock.EXTRA_MINUTES, 0);
            i.putExtra(AlarmClock.EXTRA_MESSAGE, "JARVIS");
            launch(i, "Opening alarm setup for 6 AM.");
        } else if (has(c, "time", "समय", "kitne baje")) {
            String time = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());
            say("The time is " + time);
        } else if (has(c, "call", "phone", "कॉल")) {
            launch(new Intent(Intent.ACTION_DIAL), "Opening the phone dialer. Choose a contact to call.");
        } else if (has(c, "search", "google", "सर्च", "ढूंढो")) {
            String query = c.replace("search", "").replace("google", "")
                    .replace("jarvis", "").replace("सर्च", "").trim();
            if (query.isEmpty()) query = "latest information";
            Intent i = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/search?q=" + Uri.encode(query)));
            launch(i, "Searching Google.");
        } else if (has(c, "hello", "hi jarvis", "नमस्ते", "हेलो")) {
            say(hindiMode ? "नमस्ते! मैं आपकी कैसे मदद कर सकता हूँ?" : "Hello! How can I help you?");
        } else {
            say(hindiMode
                    ? "यह command अभी मेरे पास उपलब्ध नहीं है।"
                    : "That command is not available in this version yet.");
        }
    }

    private boolean has(String value, String... terms) {
        for (String term : terms) if (value.contains(term)) return true;
        return false;
    }

    private void findFlashCamera() {
        try {
            for (String id : camera.getCameraIdList()) {
                Boolean flash = camera.getCameraCharacteristics(id)
                        .get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
                if (Boolean.TRUE.equals(flash)) { cameraId = id; break; }
            }
        } catch (Exception ignored) {}
    }

    private void setTorch(boolean enabled) {
        if (cameraId == null) { say("This phone has no available flash."); return; }
        if (checkSelfPermission(Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, 11);
            say("Please allow camera permission and try again.");
            return;
        }
        try {
            camera.setTorchMode(cameraId, enabled);
            torchOn = enabled;
            say(enabled ? "Flashlight turned on." : "Flashlight turned off.");
        } catch (Exception e) {
            say("I couldn't change the flashlight.");
        }
    }

    private void openPackage(String packageName, String appName) {
        Intent appIntent = getPackageManager().getLaunchIntentForPackage(packageName);
        if (appIntent != null) {
            launch(appIntent, "Opening " + appName + ".");
            return;
        }

        // Fallback: open the official website if the app launch intent is unavailable.
        if ("com.google.android.youtube".equals(packageName)) {
            Intent webIntent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.youtube.com/"));
            launch(webIntent, "Opening YouTube.");
            return;
        }

        if ("com.whatsapp".equals(packageName)) {
            Intent webIntent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.whatsapp.com/"));
            launch(webIntent, "Opening WhatsApp.");
            return;
        }

        say(appName + " is not installed or cannot be opened.");
    }

    private void launch(Intent i, String message) {
        try {
            startActivity(i);
            say(message);
        } catch (Exception e) {
            say("I couldn't open the required app or setting.");
        }
    }

    @Override protected void onDestroy() {
        if (recognizer != null) recognizer.destroy();
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}
