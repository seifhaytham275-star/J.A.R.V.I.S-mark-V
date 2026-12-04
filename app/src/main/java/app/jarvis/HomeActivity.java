package app.jarvis;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class HomeActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(32, 32, 32, 32);
        root.setBackgroundColor(Color.rgb(5, 12, 24));

        TextView title = new TextView(this);
        title.setText("J.A.R.V.I.S");
        title.setTextColor(Color.rgb(80, 190, 255));
        title.setTextSize(34);
        title.setTypeface(Typeface.create("sans-serif-light", Typeface.BOLD));
        title.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(this);
        subtitle.setText("MARK V  •  ANDROID BUILD");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(13);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 16, 0, 0);

        TextView note = new TextView(this);
        note.setText("Build environment is ready. Add the original JARVIS app source to restore its full features.");
        note.setTextColor(Color.WHITE);
        note.setTextSize(15);
        note.setGravity(Gravity.CENTER);
        note.setPadding(0, 36, 0, 0);

        root.addView(title);
        root.addView(subtitle);
        root.addView(note);
        setContentView(root);
    }
}
