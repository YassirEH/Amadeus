package com.example.amadeus;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;

/** Screen 2: registration form. Every field is mandatory. */
public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilFirstName, tilLastName, tilEmail, tilPassword, tilConfirm;
    private TextInputEditText etFirstName, etLastName, etEmail, etPassword, etConfirm;
    private RadioGroup rgGender;
    private TextView tvGenderError, tvLanguagesError;
    private CheckBox[] languageBoxes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_register);
        Screens.applyInsets(findViewById(R.id.main));

        tilFirstName = findViewById(R.id.tilFirstName);
        tilLastName = findViewById(R.id.tilLastName);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirm = findViewById(R.id.tilConfirm);

        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);

        rgGender = findViewById(R.id.rgGender);
        tvGenderError = findViewById(R.id.tvGenderError);
        tvLanguagesError = findViewById(R.id.tvLanguagesError);

        languageBoxes = new CheckBox[]{
                findViewById(R.id.cbEnglish),
                findViewById(R.id.cbFrench),
                findViewById(R.id.cbArabic),
                findViewById(R.id.cbSpanish),
                findViewById(R.id.cbGerman),
                findViewById(R.id.cbJapanese)
        };

        // Back: close the form and return to the welcome screen
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnOk).setOnClickListener(v -> onOkClicked());
    }

    private void onOkClicked() {
        String firstName = textOf(etFirstName);
        String lastName = textOf(etLastName);
        String email = textOf(etEmail);
        String password = textOf(etPassword);
        String confirm = textOf(etConfirm);

        // "missing" = an empty field; "valid" = everything is correct
        boolean missing = false;
        missing |= !require(tilFirstName, firstName);
        missing |= !require(tilLastName, lastName);
        missing |= !require(tilEmail, email);
        missing |= !require(tilPassword, password);
        missing |= !require(tilConfirm, confirm);
        boolean valid = !missing;

        if (!email.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.err_email));
            valid = false;
        }

        if (!password.isEmpty() && !confirm.isEmpty() && !password.equals(confirm)) {
            tilConfirm.setError(getString(R.string.err_password_mismatch));
            valid = false;
        }

        // Gender (radio)
        int checkedId = rgGender.getCheckedRadioButtonId();
        String gender = null;
        if (checkedId == -1) {
            tvGenderError.setVisibility(View.VISIBLE);
            missing = true;
            valid = false;
        } else {
            tvGenderError.setVisibility(View.GONE);
            gender = ((RadioButton) findViewById(checkedId)).getText().toString();
        }

        // Languages (checkboxes)
        ArrayList<String> languages = new ArrayList<>();
        for (CheckBox box : languageBoxes) {
            if (box.isChecked()) {
                languages.add(box.getText().toString());
            }
        }
        if (languages.isEmpty()) {
            tvLanguagesError.setVisibility(View.VISIBLE);
            missing = true;
            valid = false;
        } else {
            tvLanguagesError.setVisibility(View.GONE);
        }

        if (!valid) {
            Toast.makeText(this, missing ? R.string.err_form : R.string.err_check,
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Everything is OK: send the data to the confirmation screen
        Intent intent = new Intent(this, ConfirmActivity.class);
        intent.putExtra(UserPrefs.FIRST_NAME, firstName);
        intent.putExtra(UserPrefs.LAST_NAME, lastName);
        intent.putExtra(UserPrefs.EMAIL, email);
        intent.putExtra(UserPrefs.PASSWORD, password);
        intent.putExtra(UserPrefs.GENDER, gender);
        intent.putStringArrayListExtra(UserPrefs.LANGUAGES, languages);
        startActivity(intent);
    }

    /** Shows an error under the field when it is empty. Returns true when filled. */
    private boolean require(TextInputLayout layout, String value) {
        if (value.isEmpty()) {
            layout.setError(getString(R.string.err_required));
            return false;
        }
        layout.setError(null);
        return true;
    }

    private static String textOf(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }
}
