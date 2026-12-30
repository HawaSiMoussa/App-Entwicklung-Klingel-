package com.example.klingel;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/** Registrierung mit E-Mail, Passwort und Passwort-Bestätigung. */
public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout emailLayout;
    private TextInputLayout passwordLayout;
    private TextInputLayout confirmLayout;
    private EditText emailInput;
    private EditText passwordInput;
    private EditText confirmInput;
    private Button registerButton;

    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        auth = FirebaseAuth.getInstance();
        auth.setLanguageCode("de"); // Mails von Firebase auf Deutsch

        // Elemente aus dem Layout holen
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        emailLayout = findViewById(R.id.layout_email);
        passwordLayout = findViewById(R.id.layout_password);
        confirmLayout = findViewById(R.id.layout_password_confirm);
        emailInput = findViewById(R.id.input_email);
        passwordInput = findViewById(R.id.input_password);
        confirmInput = findViewById(R.id.input_password_confirm);
        registerButton = findViewById(R.id.button_register);
        Button loginButton = findViewById(R.id.button_to_login);

        // Festlegen, was beim Anklicken passiert
        toolbar.setNavigationOnClickListener(v -> finish());
        registerButton.setOnClickListener(v -> register());
        loginButton.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish(); // "Zurück" führt dann zum Startbildschirm
        });
    }

    private void register() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString();
        String confirmation = confirmInput.getText().toString();

        // 1. Eingaben prüfen
        boolean emailOk = AuthHelper.checkEmail(emailLayout, email);
        boolean passwordOk = AuthHelper.checkNewPassword(passwordLayout, password);
        boolean confirmationOk = AuthHelper.checkMatch(confirmLayout, password, confirmation);

        if (!emailOk || !passwordOk || !confirmationOk) {
            return;
        }

        // 2. Button sperren, damit das Konto nicht doppelt angelegt wird
        registerButton.setEnabled(false);

        // 3. Konto bei Firebase anlegen, der Nutzer ist danach automatisch angemeldet
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    sendVerificationMail();
                    AuthHelper.openAndClearHistory(this, MainActivity.class);
                })
                .addOnFailureListener(e -> {
                    registerButton.setEnabled(true);
                    showMessage(AuthHelper.getErrorText(e));
                });
    }

    /** Schickt die Bestätigungsmail. Der Link darin wird von Firebase verarbeitet. */
    private void sendVerificationMail() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            return;
        }

        user.sendEmailVerification()
                .addOnSuccessListener(unused -> showMessage(R.string.auth_verification_sent))
                .addOnFailureListener(e -> showMessage(R.string.auth_verification_failed));
    }

    private void showMessage(int text) {
        // Der App-Context funktioniert auch, wenn dieser Bildschirm schon geschlossen ist
        Toast.makeText(getApplicationContext(), text, Toast.LENGTH_LONG).show();
    }
}
