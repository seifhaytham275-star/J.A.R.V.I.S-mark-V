package app.jarvis;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Locale;

public class HomeActivity extends Activity implements TextToSpeech.OnInitListener {
    private static final int REQUEST_SPEECH = 4101;
    private static final int REQUEST_AUDIO = 4102;
    private TextToSpeech tts;
    private TextView status;
    private TextView insight;
    private EditText commandInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tts = new TextToSpeech(this, this);
        renderScreen();
        handleIncomingIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIncomingIntent(intent);
    }

    @Override
    public void onInit(int result) {
        if (result == TextToSpeech.SUCCESS) tts.setLanguage(Locale.UK);
    }

    private void renderScreen() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 34, 28, 28);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(Color.rgb(5, 12, 24));

        TextView title = new TextView(this);
        title.setText("J.A.R.V.I.S");
        title.setTextColor(Color.rgb(80, 190, 255));
        title.setTextSize(32);
        title.setTypeface(Typeface.create("sans-serif-light", Typeface.BOLD));
        title.setGravity(Gravity.CENTER);
        root.addView(title, matchWrap());

        TextView version = new TextView(this);
        version.setText("MARK VI  //  PERSONAL AUTOMATION");
        version.setTextColor(Color.rgb(120, 190, 225));
        version.setTextSize(11);
        version.setLetterSpacing(0.15f);
        version.setGravity(Gravity.CENTER);
        version.setPadding(0, 8, 0, 28);
        root.addView(version, matchWrap());

        TextView section = new TextView(this);
        section.setText("VYBE MUSIC CONTROL");
        section.setTextColor(Color.WHITE);
        section.setTextSize(18);
        section.setTypeface(null, Typeface.BOLD);
        root.addView(section, matchWrap());

        TextView helper = new TextView(this);
        helper.setText("Tell JARVIS what you want to hear. It can open VYBE search, your library and your listening insights.");
        helper.setTextColor(Color.LTGRAY);
        helper.setTextSize(14);
        helper.setPadding(0, 10, 0, 16);
        root.addView(helper, matchWrap());

        commandInput = new EditText(this);
        commandInput.setSingleLine(true);
        commandInput.setHint("Try: Play The Weeknd");
        commandInput.setHintTextColor(Color.GRAY);
        commandInput.setTextColor(Color.WHITE);
        commandInput.setPadding(18, 14, 18, 14);
        commandInput.setBackgroundColor(Color.rgb(20, 34, 52));
        root.addView(commandInput, matchWrap());

        Button run = makeButton("RUN COMMAND");
        run.setOnClickListener(v -> processCommand(commandInput.getText().toString()));
        root.addView(run, matchWrap());

        Button mic = makeButton("VOICE COMMAND");
        mic.setOnClickListener(v -> startVoiceInput());
        root.addView(mic, matchWrap());

        Button library = makeButton("OPEN VYBE LIBRARY");
        library.setOnClickListener(v -> openVybe("vybe://library"));
        root.addView(library, matchWrap());

        Button insights = makeButton("MY MUSIC INSIGHTS");
        insights.setOnClickListener(v -> openVybe("vybe://insights"));
        root.addView(insights, matchWrap());

        status = new TextView(this);
        status.setText("SYSTEM READY  •  VYBE LINK AVAILABLE");
        status.setTextColor(Color.rgb(90, 220, 190));
        status.setTextSize(12);
        status.setPadding(0, 24, 0, 12);
        root.addView(status, matchWrap());

        insight = new TextView(this);
        insight.setText("VYBE listening insights will appear here after synchronization.");
        insight.setTextColor(Color.WHITE);
        insight.setTextSize(14);
        insight.setPadding(16, 18, 16, 18);
        insight.setBackgroundColor(Color.rgb(16, 25, 42));
        root.addView(insight, matchWrap());

        TextView footer = new TextView(this);
        footer.setText("Automation is handled locally through Android app links. YouTube playback remains inside VYBE's official player.");
        footer.setTextColor(Color.GRAY);
        footer.setTextSize(11);
        footer.setPadding(0, 20, 0, 10);
        root.addView(footer, matchWrap());

        scroll.addView(root);
        setContentView(scroll);
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
    }

    private Button makeButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(Color.WHITE);
        button.setAllCaps(false);
        button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(25, 82, 125)));
        LinearLayout.LayoutParams params = matchWrap();
        params.topMargin = 10;
        button.setLayoutParams(params);
        return button;
    }

    private void startVoiceInput() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQUEST_AUDIO);
            return;
        }
        try {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "What should I play?");
            startActivityForResult(intent, REQUEST_SPEECH);
        } catch (ActivityNotFoundException ex) {
            speak("Voice recognition is not available on this device.");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_SPEECH && resultCode == RESULT_OK && data != null) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty()) {
                commandInput.setText(results.get(0));
                processCommand(results.get(0));
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_AUDIO && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startVoiceInput();
        } else if (requestCode == REQUEST_AUDIO) {
            speak("Microphone permission is needed for voice commands.");
        }
    }

    private void processCommand(String raw) {
        String command = raw == null ? "" : raw.trim();
        String lower = command.toLowerCase(Locale.ROOT);
        if (command.isEmpty()) {
            speak("Tell me what you would like to listen to.");
            return;
        }

        if (lower.contains("top artist") || lower.contains("music insights") || lower.contains("listening stats")) {
            openVybe("vybe://insights");
            speak("Opening your VYBE listening insights.");
            return;
        }
        if (lower.contains("open library") || lower.contains("my library")) {
            openVybe("vybe://library");
            speak("Opening your music library.");
            return;
        }

        String query = command;
        String[] prefixes = {"jarvis", "play music", "play", "put on", "search for"};
        for (String prefix : prefixes) {
            if (query.toLowerCase(Locale.ROOT).startsWith(prefix)) {
                query = query.substring(prefix.length()).trim();
                break;
            }
        }
        if (query.isEmpty()) query = "music";
        openVybe("vybe://search?q=" + Uri.encode(query));
        speak("Searching VYBE for " + query + ".");
    }

    private void openVybe(String deepLink) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(deepLink));
            intent.setPackage("com.seifhaytham.vybe");
            startActivity(intent);
            status.setText("VYBE CONNECTED  •  COMMAND SENT");
        } catch (ActivityNotFoundException ex) {
            status.setText("VYBE NOT FOUND  •  INSTALL VYBE FIRST");
            Toast.makeText(this, "Install VYBE to use music automation.", Toast.LENGTH_LONG).show();
            speak("I could not find VYBE on this device.");
        }
    }

    private void handleIncomingIntent(Intent intent) {
        if (intent == null || intent.getData() == null) return;
        Uri data = intent.getData();
        if (!"vybe".equals(data.getScheme()) || !"insights".equals(data.getHost())) return;
        String plays = data.getQueryParameter("plays");
        String artist = data.getQueryParameter("topArtist");
        String track = data.getQueryParameter("topTrack");
        String recent = data.getQueryParameter("recent");
        String summary = "VYBE LISTENING REPORT\n\nPlay sessions: " + safe(plays)
            + "\nMost played artist: " + safe(artist)
            + "\nMost played track: " + safe(track)
            + "\n\nRecent listening:\n" + safe(recent).replace(";", "\n");
        insight.setText(summary);
        status.setText("VYBE INSIGHTS SYNCHRONIZED");
        speak("Your VYBE listening report has been synchronized.");
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "Not available yet" : value;
    }

    private void speak(String message) {
        if (status != null) status.setText(message);
        if (tts != null) tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis-response");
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
