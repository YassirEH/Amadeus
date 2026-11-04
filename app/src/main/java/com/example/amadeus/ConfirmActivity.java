package com.example.amadeus;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import java.util.ArrayList;

/** Screen 3: shows the registration data. OK saves it, Cancel goes back to the form. */
public class ConfirmActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_confirm);
        Screens.applyInsets(findViewById(R.id.main));

        Intent data = getIntent();
        String firstName = data.getStringExtra(UserPrefs.FIRST_NAME);
        String lastName = data.getStringExtra(UserPrefs.LAST_NAME);
        String email = data.getStringExtra(UserPrefs.EMAIL);
        String password = data.getStringExtra(UserPrefs.PASSWORD);
        String gender = data.getStringExtra(UserPrefs.GENDER);
        ArrayList<String> languageList = data.getStringArrayListExtra(UserPrefs.LANGUAGES);
        String languages = languageList == null ? "" : TextUtils.join(", ", languageList);

        ((TextView) findViewById(R.id.tvFirstName)).setText(firstName);
        ((TextView) findViewById(R.id.tvLastName)).setText(lastName);
        ((TextView) findViewById(R.id.tvEmail)).setText(email);
        ((TextView) findViewById(R.id.tvPassword)).setText(mask(password));
        ((TextView) findViewById(R.id.tvGender)).setText(gender);
        ((TextView) findViewById(R.id.tvLanguages)).setText(languages);

        // Cancel: close this screen -> back to the (still filled) registration form
        findViewById(R.id.btnCancel).setOnClickListener(v -> finish());

        // OK: save to SharedPreferences, then open the login screen
        findViewById(R.id.btnOk).setOnClickListener(v -> {
            getSharedPreferences(UserPrefs.FILE, MODE_PRIVATE)
                    .edit()
                    .putString(UserPrefs.FIRST_NAME, firstName)
                    .putString(UserPrefs.LAST_NAME, lastName)
                    .putString(UserPrefs.EMAIL, email)
                    .putString(UserPrefs.PASSWORD, password)
                    .putString(UserPrefs.GENDER, gender)
                    .putString(UserPrefs.LANGUAGES, languages)
                    .apply();

            Toast.makeText(this, R.string.registered, Toast.LENGTH_SHORT).show();

            // Go back to the welcome screen (removing Register + Confirm from the
            // back stack) and open Login on top of it, with the email pre-filled.
            Intent home = new Intent(this, MainActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            Intent login = new Intent(this, LoginActivity.class)
                    .putExtra(UserPrefs.EMAIL, email);
            startActivities(new Intent[]{home, login});
        });
    }

    private static String mask(String password) {
        if (password == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < password.length(); i++) sb.append('•');
        return sb.toString();
    }
}
