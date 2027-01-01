package com.example.klingel;

import android.app.Activity;
import android.content.Intent;
import android.util.Log;
import android.util.Patterns;

import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;

/** Gemeinsame Hilfsmethoden für Login, Registrierung und Einstellungen. */
public final class AuthHelper {

    private static final int MIN_PASSWORD_LENGTH = 8;

    private AuthHelper() {
    }

    /**
     * Öffnet einen Bildschirm und schließt alle bisherigen. So kommt man nach dem Login
     * nicht mit "Zurück" zum Login und nach dem Logout nicht zurück in die App.
     */
    public static void openAndClearHistory(Activity from, Class<?> target) {
        Intent intent = new Intent(from, target);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        from.startActivity(intent);
    }

    /** Zeigt einen Fehler am Feld oder entfernt ihn. Liefert true, wenn die Eingabe gültig ist. */
    private static boolean check(TextInputLayout field, boolean valid, int errorText) {
        if (valid) {
            field.setError(null);
        } else {
            field.setError(field.getContext().getString(errorText));
        }
        return valid;
    }

    public static boolean checkEmail(TextInputLayout field, String email) {
        return check(field, Patterns.EMAIL_ADDRESS.matcher(email).matches(),
                R.string.auth_error_email);
    }

    public static boolean checkNewPassword(TextInputLayout field, String password) {
        return check(field, password.length() >= MIN_PASSWORD_LENGTH,
                R.string.auth_error_password_short);
    }

    public static boolean checkNotEmpty(TextInputLayout field, String password) {
        return check(field, !password.isEmpty(), R.string.auth_error_password_empty);
    }

    /** Prüft Pflichtfelder wie Vorname, Nachname und Wohn-ID. */
    public static boolean checkFilled(TextInputLayout field, String text) {
        return check(field, !text.isEmpty(), R.string.auth_error_field_empty);
    }

    public static boolean checkMatch(TextInputLayout field, String password, String confirmation) {
        return check(field, password.equals(confirmation), R.string.auth_error_password_mismatch);
    }

    /** Übersetzt Firebase-Fehler in verständliche Meldungen. Details stehen im Logcat. */
    public static int getErrorText(Exception error) {
        Log.w("KlingelAuth", "Firebase-Fehler", error);

        // Gleiche Meldung für beide Fälle, damit niemand registrierte Adressen herausfindet
        if (error instanceof FirebaseAuthInvalidCredentialsException
                || error instanceof FirebaseAuthInvalidUserException) {
            return R.string.auth_error_wrong_credentials;
        }
        if (error instanceof FirebaseAuthUserCollisionException) {
            return R.string.auth_error_email_in_use;
        }
        if (error instanceof FirebaseNetworkException) {
            return R.string.auth_error_network;
        }
        return R.string.auth_error_unknown;
    }
}