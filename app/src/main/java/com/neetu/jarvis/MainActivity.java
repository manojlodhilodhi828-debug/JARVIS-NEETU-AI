package com.neetu.jarvis;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.speech.*;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import java.text.SimpleDateFormat;
import java.util.*;
import org.json.JSONObject;

public class MainActivity extends Activity implements RecognitionListener {
    private WebView web;
    private TextToSpeech tts;
    private SpeechRecognizer recognizer;
    private final Locale hindi = new Locale("hi", "IN");

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.addJavascriptInterface(this, "Android");
        web.loadUrl("file:///android_asset/index.html");
        setContentView(web);

        tts = new TextToSpeech(this, status -> {
            if (status != TextToSpeech.SUCCESS) return;
            tts.setLanguage(hindi);
            tts.setPitch(0.8f);
            tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                public void onStart(String id) { js("setState", "speaking"); }
                public void onDone(String id) { js("setState", "idle"); }
                public void onError(String id) { js("setState", "idle"); }
            });
        });
    }

    private void js(String function, String value) {
        runOnUiThread(() -> web.evaluateJavascript(function + "(" + JSONObject.quote(value) + ")", null));
    }

    @JavascriptInterface
    public void listen() {
        runOnUiThread(() -> {
            if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 1);
                return;
            }
            if (!SpeechRecognizer.isRecognitionAvailable(this)) {
                say("इस फ़ोन में आवाज़ पहचानने की सेवा नहीं है");
                return;
            }
            tts.stop();
            if (recognizer != null) recognizer.destroy();
            recognizer = SpeechRecognizer.createSpeechRecognizer(this);
            recognizer.setRecognitionListener(this);
            Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN");
            recognizer.startListening(i);
            js("setState", "listening");
        });
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] p, int[] results) {
        if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) listen();
        else js("showReply", "माइक की अनुमति दीजिए");
    }

    private void say(String text) {
        js("showReply", text);
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "reply");
    }

    private static boolean has(String text, String... words) {
        for (String w : words) if (text.contains(w)) return true;
        return false;
    }

    private void handle(String command) {
        js("showHeard", command);
        String c = command.toLowerCase(Locale.ROOT);
        if (has(c, "खोल", "ओपन", "open", "kholo")) openApp(c);
        else if (has(c, "समय", "टाइम", "बजे", "time"))
            say("अभी समय है " + new SimpleDateFormat("h:mm a", hindi).format(new Date()));
        else if (has(c, "तारीख", "डेट", "date"))
            say("आज " + new SimpleDateFormat("d MMMM yyyy, EEEE", hindi).format(new Date()) + " है");
        else if (has(c, "नमस्ते", "हेलो", "हैलो", "hello"))
            say("नमस्ते! मैं जार्विस हूँ। बताइए, क्या करूँ?");
        else say("यह कमांड मुझे अभी नहीं आती");
    }

    private void openApp(String c) {
        if (has(c, "यूट्यूब", "youtube")) open(view("https://www.youtube.com"), "यूट्यूब");
        else if (has(c, "गूगल", "google")) open(view("https://www.google.com"), "गूगल");
        else if (has(c, "व्हाट्सएप", "वॉट्सऐप", "व्हाट्सऐप", "whatsapp"))
            open(getPackageManager().getLaunchIntentForPackage("com.whatsapp"), "व्हाट्सऐप");
        else if (has(c, "कैमरा", "camera")) open(new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA), "कैमरा");
        else {
            Intent launcher = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
            for (ResolveInfo r : getPackageManager().queryIntentActivities(launcher, 0)) {
                String name = r.loadLabel(getPackageManager()).toString();
                if (name.length() > 2 && c.contains(name.toLowerCase(Locale.ROOT))) {
                    open(getPackageManager().getLaunchIntentForPackage(r.activityInfo.packageName), name);
                    return;
                }
            }
            say("यह ऐप मुझे नहीं मिला");
        }
    }

    private Intent view(String url) { return new Intent(Intent.ACTION_VIEW, Uri.parse(url)); }

    private void open(Intent intent, String name) {
        try {
            startActivity(intent);
            say(name + " खोल रहा हूँ");
        } catch (Exception e) {
            say(name + " नहीं खुल पाया");
        }
    }

    @Override
    public void onResults(Bundle b) {
        ArrayList<String> list = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        js("setState", "idle");
        if (list != null && !list.isEmpty()) handle(list.get(0));
    }
    @Override public void onError(int error) {
        js("setState", "idle");
        js("showReply", "सुनाई नहीं दिया, फिर से बोलिए (error " + error + ")");
    }
    @Override public void onReadyForSpeech(Bundle b) {}
    @Override public void onBeginningOfSpeech() {}
    @Override public void onRmsChanged(float v) {}
    @Override public void onBufferReceived(byte[] b) {}
    @Override public void onEndOfSpeech() {}
    @Override public void onPartialResults(Bundle b) {}
    @Override public void onEvent(int type, Bundle b) {}

    @Override
    protected void onDestroy() {
        if (recognizer != null) recognizer.destroy();
        if (tts != null) tts.shutdown();
        super.onDestroy();
    }
}
