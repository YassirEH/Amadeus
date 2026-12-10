package com.example.amadeus;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Screen 4: checks email + password against the saved account. */
public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_login);
        Screens.applyInsets(findViewById(R.id.main));

        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        // Pre-fill the email when coming from the confirmation screen
        String email = getIntent().getStringExtra(UserPrefs.EMAIL);
        if (email != null) {
            etEmail.setText(email);
            etPassword.requestFocus();
        }

        // Cancel: back to the welcome screen
        findViewById(R.id.btnCancel).setOnClickListener(v -> {
            Intent home = new Intent(this, MainActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(home);
            finish();
        });

        findViewById(R.id.btnOk).setOnClickListener(v -> onOkClicked());
    }

    private void onOkClicked() {
        String email = textOf(etEmail);
        String password = textOf(etPassword);

        tilEmail.setError(email.isEmpty() ? getString(R.string.err_required) : null);
        tilPassword.setError(password.isEmpty() ? getString(R.string.err_required) : null);
        if (email.isEmpty() || password.isEmpty()) return;

        AmadeusDb db = AmadeusDb.get(this);
        if (!db.emailExists(email)) {
            Toast.makeText(this, R.string.err_no_account, Toast.LENGTH_SHORT).show();
            return;
        }

        AmadeusDb.User user = db.login(email, password);
        if (user == null) {
            tilPassword.setError(getString(R.string.err_login));
            return;
        }

        // Stay signed in until the user taps Disconnect
        Session.signIn(this, user.id);
        startActivity(TodoActivity.intent(this));
        finish();
    }

    private static String textOf(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }
}
