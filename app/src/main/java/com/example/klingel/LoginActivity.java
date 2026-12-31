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

/** Login mit E-Mail und Passwort über Firebase Authentication. */
public class LoginActivity extends AppCompatActivity {

    private TextInputLayout emailLayout;
    private TextInputLayout passwordLayout;
    private EditText emailInput;
    private EditText passwordInput;
    private Button loginButton;

    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();
        auth.setLanguageCode("de"); // Mails von Firebase auf Deutsch

        // Elemente aus dem Layout holen
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        emailLayout = findViewById(R.id.layout_email);
        passwordLayout = findViewById(R.id.layout_password);
        emailInput = findViewById(R.id.input_email);
        passwordInput = findViewById(R.id.input_password);
        loginButton = findViewById(R.id.button_login);
        Button forgotPasswordButton = findViewById(R.id.button_forgot_password);
        Button registerButton = findViewById(R.id.button_to_register);

        // Festlegen, was beim Anklicken passiert
        toolbar.setNavigationOnClickListener(v -> finish());
        loginButton.setOnClickListener(v -> login());
        forgotPasswordButton.setOnClickListener(v -> sendResetMail());
        registerButton.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
            finish(); // "Zurück" führt dann zum Startbildschirm
        });
    }

    private void login() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString();

        // 1. Eingaben prüfen
        boolean emailOk = AuthHelper.checkEmail(emailLayout, email);
        boolean passwordOk = AuthHelper.checkNotEmpty(passwordLayout, password);

        if (!emailOk || !passwordOk) {
            return;
        }

        // 2. Button sperren, damit die Anfrage nicht doppelt gesendet wird
        loginButton.setEnabled(false);

        // 3. Firebase prüft die Zugangsdaten
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result ->
                        AuthHelper.openAndClearHistory(this, MainActivity.class))
                .addOnFailureListener(e -> {
                    loginButton.setEnabled(true);
                    showMessage(AuthHelper.getErrorText(e));
                });
    }

    /** "Passwort vergessen?": schickt den Link an die Adresse aus dem E-Mail-Feld. */
    private void sendResetMail() {
        String email = emailInput.getText().toString().trim();

        if (!AuthHelper.checkEmail(emailLayout, email)) {
            return;
        }

        auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(unused -> showMessage(R.string.auth_reset_sent))
                .addOnFailureListener(e -> showMessage(AuthHelper.getErrorText(e)));
    }

    private void showMessage(int text) {
        Toast.makeText(getApplicationContext(), text, Toast.LENGTH_LONG).show();
    }
}
