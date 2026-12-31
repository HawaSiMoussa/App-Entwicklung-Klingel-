package com.example.klingel;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;

/** Einstellungen: Passwort zurücksetzen, Abmelden und Profil löschen. */
public class SettingsActivity extends AppCompatActivity {

    private TextView emailText;
    private TextView verifiedText;

    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        auth = FirebaseAuth.getInstance();
        auth.setLanguageCode("de"); // Mails von Firebase auf Deutsch

        // Elemente aus dem Layout holen
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        emailText = findViewById(R.id.text_email);
        verifiedText = findViewById(R.id.text_verified);
        Button resetPasswordButton = findViewById(R.id.button_reset_password);
        Button logoutButton = findViewById(R.id.button_logout);
        Button deleteButton = findViewById(R.id.button_delete_profile);

        // Festlegen, was beim Anklicken passiert
        toolbar.setNavigationOnClickListener(v -> finish());
        resetPasswordButton.setOnClickListener(v -> sendResetMail());
        logoutButton.setOnClickListener(v -> logout());
        deleteButton.setOnClickListener(v -> showDeleteDialog());
    }

    /** Wird auch aufgerufen, wenn der Nutzer aus seinem Mailprogramm zurückkommt. */
    @Override
    protected void onResume() {
        super.onResume();

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            logout();
            return;
        }
        showUser(user);

        // Aktuellen Stand vom Server holen, z. B. ob die E-Mail inzwischen bestätigt wurde
        user.reload()
                .addOnSuccessListener(unused -> showUser(user))
                .addOnFailureListener(e -> {
                    // Nach einer Passwortänderung wird die alte Anmeldung ungültig
                    if (!isFinishing() && e instanceof FirebaseAuthInvalidUserException) {
                        showMessage(R.string.auth_login_again);
                        logout();
                    }
                });
    }

    private void showUser(FirebaseUser user) {
        emailText.setText(user.getEmail());

        if (user.isEmailVerified()) {
            verifiedText.setText(R.string.settings_email_verified);
        } else {
            verifiedText.setText(R.string.settings_email_not_verified);
        }
    }

    /** Schickt die Mail direkt an die Adresse des angemeldeten Nutzers. */
    private void sendResetMail() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null || user.getEmail() == null) {
            return;
        }

        auth.sendPasswordResetEmail(user.getEmail())
                .addOnSuccessListener(unused -> showMessage(R.string.settings_reset_sent))
                .addOnFailureListener(e -> showMessage(AuthHelper.getErrorText(e)));
    }

    private void logout() {
        auth.signOut();
        AuthHelper.openAndClearHistory(this, StartActivity.class);
    }

    /** Löschen ist endgültig, deshalb Rückfrage mit Passwort. */
    private void showDeleteDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_delete_profile, null);
        EditText passwordInput = dialogView.findViewById(R.id.input_password);

        // Context aus dem Layout, damit der Dialog die Klingel-Farben übernimmt
        new MaterialAlertDialogBuilder(emailText.getContext())
                .setTitle(R.string.settings_delete_title)
                .setMessage(R.string.settings_delete_message)
                .setView(dialogView)
                .setNegativeButton(R.string.settings_cancel, null)
                .setPositiveButton(R.string.settings_delete_confirm, (dialog, which) ->
                        deleteProfile(passwordInput.getText().toString()))
                .show();
    }

    private void deleteProfile(String password) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null || user.getEmail() == null) {
            return;
        }
        if (password.isEmpty()) {
            showMessage(R.string.auth_error_password_empty);
            return;
        }

        // Firebase erlaubt das Löschen nur kurz nach einer Anmeldung.
        // Deshalb erst mit dem Passwort neu anmelden und nur bei Erfolg löschen.
        AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), password);

        user.reauthenticate(credential)
                .addOnSuccessListener(unused -> deleteUser(user))
                .addOnFailureListener(e -> showMessage(AuthHelper.getErrorText(e)));
    }

    private void deleteUser(FirebaseUser user) {
        user.delete()
                .addOnSuccessListener(unused -> {
                    showMessage(R.string.settings_delete_success);
                    logout();
                })
                .addOnFailureListener(e -> showMessage(AuthHelper.getErrorText(e)));
    }

    private void showMessage(int text) {
        Toast.makeText(getApplicationContext(), text, Toast.LENGTH_LONG).show();
    }
}
