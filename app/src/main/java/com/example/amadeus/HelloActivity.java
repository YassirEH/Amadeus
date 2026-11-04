package com.example.amadeus;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

/** Screen 5: Amadeus says hello to the user, typed out like a visual-novel dialog. */
public class HelloActivity extends AppCompatActivity {

    private static final long TYPE_DELAY_MS = 35;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView tvMessage;
    private String message;
    private int shown = 0;

    private final Runnable typeNextChar = new Runnable() {
        @Override
        public void run() {
            if (shown < message.length()) {
                shown++;
                tvMessage.setText(message.substring(0, shown));
                handler.postDelayed(this, TYPE_DELAY_MS);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_hello);
        Screens.applyInsets(findViewById(R.id.main));

        String firstName = getIntent().getStringExtra(UserPrefs.FIRST_NAME);
        String lastName = getIntent().getStringExtra(UserPrefs.LAST_NAME);
        message = getString(R.string.hello_message, firstName, lastName);

        tvMessage = findViewById(R.id.tvMessage);
        handler.post(typeNextChar);

        // Tap the dialog to show the whole message at once
        tvMessage.setOnClickListener(v -> {
            handler.removeCallbacks(typeNextChar);
            shown = message.length();
            tvMessage.setText(message);
        });

        findViewById(R.id.btnDisconnect).setOnClickListener(v -> {
            Intent home = new Intent(this, MainActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(home);
            finish();
        });
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(typeNextChar);
        super.onDestroy();
    }
}
