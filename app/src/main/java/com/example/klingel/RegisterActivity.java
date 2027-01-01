package com.example.klingel;

import android.content.Intent;
import android.os.Bundle;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Registrierung mit Name, Wohn-ID, E-Mail und Passwort. Jede Wohn-ID gilt für eine Person. */
public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout firstNameLayout;
    private TextInputLayout lastNameLayout;
    private TextInputLayout wohnIdLayout;
    private TextInputLayout emailLayout;
    private TextInputLayout passwordLayout;
    private TextInputLayout confirmLayout;
    private EditText firstNameInput;
    private EditText lastNameInput;
    private EditText wohnIdInput;
    private EditText emailInput;
    private EditText passwordInput;
    private EditText confirmInput;
    private Button registerButton;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        auth.setLanguageCode("de"); // Mails von Firebase auf Deutsch

        // Elemente aus dem Layout holen
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        firstNameLayout = findViewById(R.id.layout_first_name);
        lastNameLayout = findViewById(R.id.layout_last_name);
        wohnIdLayout = findViewById(R.id.layout_wohn_id);
        emailLayout = findViewById(R.id.layout_email);
        passwordLayout = findViewById(R.id.layout_password);
        confirmLayout = findViewById(R.id.layout_password_confirm);
        firstNameInput = findViewById(R.id.input_first_name);
        lastNameInput = findViewById(R.id.input_last_name);
        wohnIdInput = findViewById(R.id.input_wohn_id);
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
        String firstName = firstNameInput.getText().toString().trim();
        String lastName = lastNameInput.getText().toString().trim();
        String wohnId = wohnIdInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString();
        String confirmation = confirmInput.getText().toString();

        // 1. Eingaben prüfen
        boolean firstNameOk = AuthHelper.checkFilled(firstNameLayout, firstName);
        boolean lastNameOk = AuthHelper.checkFilled(lastNameLayout, lastName);
        boolean wohnIdOk = AuthHelper.checkFilled(wohnIdLayout, wohnId);
        boolean emailOk = AuthHelper.checkEmail(emailLayout, email);
        boolean passwordOk = AuthHelper.checkNewPassword(passwordLayout, password);
        boolean confirmationOk = AuthHelper.checkMatch(confirmLayout, password, confirmation);

        if (!firstNameOk || !lastNameOk || !wohnIdOk
                || !emailOk || !passwordOk || !confirmationOk) {
            return;
        }

        // 2. Button sperren, damit das Konto nicht doppelt angelegt wird
        registerButton.setEnabled(false);

        // 3. Konto bei Firebase anlegen, der Nutzer ist danach automatisch angemeldet
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result ->
                        saveProfile(result.getUser(), firstName, lastName, wohnId))
                .addOnFailureListener(e -> {
                    registerButton.setEnabled(true);
                    showMessage(AuthHelper.getErrorText(e));
                });
    }

    /**
     * Speichert Name und Wohn-ID in Firestore, genauso aufgebaut wie in der ProfileActivity.
     * Die Transaktion sorgt dafür, dass eine Wohn-ID nicht zweimal vergeben wird.
     */
    private void saveProfile(FirebaseUser user, String firstName, String lastName, String wohnId) {
        String encodedWohnId = Base64.encodeToString(
                wohnId.toUpperCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8),
                Base64.URL_SAFE | Base64.NO_PADDING | Base64.NO_WRAP);

        DocumentReference userRef = db.collection("users").document(user.getUid());
        DocumentReference wohnIdRef = db.collection("wohnIds").document(encodedWohnId);

        Map<String, Object> profile = new HashMap<>();
        profile.put("vorname", firstName);
        profile.put("nachname", lastName);
        profile.put("wohnId", wohnId);
        profile.put("uid", user.getUid());

        Map<String, Object> wohnIdClaim = new HashMap<>();
        wohnIdClaim.put("uid", user.getUid());

        db.runTransaction(transaction -> {
            if (transaction.get(wohnIdRef).exists()) {
                return false; // Wohn-ID gehört schon jemandem
            }
            transaction.set(userRef, profile);
            transaction.set(wohnIdRef, wohnIdClaim);
            return true;
        }).addOnSuccessListener(saved -> {
            if (saved) {
                sendVerificationMail();
                AuthHelper.openAndClearHistory(this, MainActivity.class);
            } else {
                undoRegistration(user, R.string.register_error_wohn_id_taken);
            }
        }).addOnFailureListener(e -> undoRegistration(user, AuthHelper.getErrorText(e)));
    }

    /** Löscht das neue Konto wieder, damit man es mit derselben E-Mail erneut versuchen kann. */
    private void undoRegistration(FirebaseUser user, int errorText) {
        user.delete()
                .addOnSuccessListener(unused -> {
                    registerButton.setEnabled(true);
                    if (errorText == R.string.register_error_wohn_id_taken) {
                        wohnIdLayout.setError(getString(errorText));
                    }
                    showMessage(errorText);
                })
                .addOnFailureListener(e -> {
                    // Konto besteht noch, die Angaben kann man im Profil nachtragen
                    showMessage(R.string.register_profile_missing);
                    AuthHelper.openAndClearHistory(this, MainActivity.class);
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