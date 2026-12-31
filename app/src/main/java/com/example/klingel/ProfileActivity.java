package com.example.klingel;

import android.content.Intent;
import android.os.Bundle;
import android.util.Base64;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Transaction;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {
    private EditText inputFirstName;
    private EditText inputLastName;
    private EditText inputWohnId;
    private Button saveProfileButton;
    private TextView profileName;

    private FirebaseFirestore db;
    private FirebaseUser user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        db = FirebaseFirestore.getInstance();
        user = FirebaseAuth.getInstance().getCurrentUser();

        profileName = findViewById(R.id.profileName);
        TextView profileEmail = findViewById(R.id.profileEmail);
        TextView settingsButton = findViewById(R.id.settingsButton);
        TextView myPostsButton = findViewById(R.id.myPostsButton);

        inputFirstName = findViewById(R.id.inputFirstName);
        inputLastName = findViewById(R.id.inputLastName);
        inputWohnId = findViewById(R.id.inputWohnId);
        saveProfileButton = findViewById(R.id.saveProfileButton);

        if (user != null) {
            String email = user.getEmail();
            profileEmail.setText(email != null ? email : "Keine E-Mail vorhanden");
            loadProfile();
        } else {
            Toast.makeText(ProfileActivity.this, "Bitte melde dich zuerst an.",
                    Toast.LENGTH_LONG).show();
        }

        saveProfileButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveProfile();
            }
        });

        settingsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ProfileActivity.this, SettingsActivity.class));
            }
        });

        myPostsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ProfileActivity.this, OwnPostsActivity.class));
            }
        });

        BottomNavigationView bottomNavigation = findViewById(R.id.bottom_navigation);
        bottomNavigation.setSelectedItemId(R.id.profileFragment);

        bottomNavigation.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(MenuItem item) {
                int id = item.getItemId();

                if (id == R.id.addFragment) {
                    startActivity(new Intent(ProfileActivity.this, CreatePostActivity.class));
                    return false;
                } else if (id == R.id.homeFragment) {
                    startActivity(new Intent(ProfileActivity.this, MainActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.searchFragment) {
                    startActivity(new Intent(ProfileActivity.this, SearchActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.profileFragment) {
                    return true;
                }
                return false;
            }
        });
    }

    private void loadProfile() {
        DocumentReference userRef = db.collection("users").document(user.getUid());

        userRef.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot document) {
                if (document.exists()) {
                    String firstName = document.getString("vorname");
                    String lastName = document.getString("nachname");
                    String wohnId = document.getString("wohnId");

                    inputFirstName.setText(firstName != null ? firstName : "");
                    inputLastName.setText(lastName != null ? lastName : "");
                    inputWohnId.setText(wohnId != null ? wohnId : "");

                    if (firstName != null && lastName != null) {
                        profileName.setText(firstName + " " + lastName);
                    }

                    lockProfileFields();
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(Exception error) {
                Toast.makeText(ProfileActivity.this, "Profil konnte nicht geladen werden.",
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void saveProfile() {
        if (user == null) {
            return;
        }

        final String firstName = inputFirstName.getText().toString().trim();
        final String lastName = inputLastName.getText().toString().trim();
        final String wohnId = inputWohnId.getText().toString().trim();

        if (firstName.isEmpty() || lastName.isEmpty() || wohnId.isEmpty()) {
            Toast.makeText(ProfileActivity.this, "Bitte fülle alle drei Felder aus.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String encodedWohnId = Base64.encodeToString(
                wohnId.toUpperCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8),
                Base64.URL_SAFE | Base64.NO_PADDING | Base64.NO_WRAP);

        final DocumentReference userRef = db.collection("users").document(user.getUid());
        final DocumentReference wohnIdRef = db.collection("wohnIds").document(encodedWohnId);

        saveProfileButton.setEnabled(false);

        db.runTransaction(new Transaction.Function<Boolean>() {
            @Override
            public Boolean apply(Transaction transaction) throws FirebaseFirestoreException {
                DocumentSnapshot userDocument = transaction.get(userRef);
                DocumentSnapshot wohnIdDocument = transaction.get(wohnIdRef);

                if (userDocument.exists() || wohnIdDocument.exists()) {
                    return false;
                }

                Map<String, Object> profile = new HashMap<>();
                profile.put("vorname", firstName);
                profile.put("nachname", lastName);
                profile.put("wohnId", wohnId);
                profile.put("uid", user.getUid());

                Map<String, Object> wohnIdClaim = new HashMap<>();
                wohnIdClaim.put("uid", user.getUid());

                transaction.set(userRef, profile);
                transaction.set(wohnIdRef, wohnIdClaim);
                return true;
            }
        }).addOnSuccessListener(new OnSuccessListener<Boolean>() {
            @Override
            public void onSuccess(Boolean saved) {
                saveProfileButton.setEnabled(true);

                if (saved) {
                    profileName.setText(firstName + " " + lastName);
                    lockProfileFields();
                    Toast.makeText(ProfileActivity.this, "Deine Angaben wurden gespeichert.",
                            Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(ProfileActivity.this,
                            "Dein Profil existiert bereits oder diese Wohn-ID ist vergeben.",
                            Toast.LENGTH_LONG).show();
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(Exception error) {
                saveProfileButton.setEnabled(true);
                Toast.makeText(ProfileActivity.this,
                        "Speichern fehlgeschlagen: " + error.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void lockProfileFields() {
        inputFirstName.setEnabled(false);
        inputLastName.setEnabled(false);
        inputWohnId.setEnabled(false);

        inputFirstName.setFocusable(false);
        inputLastName.setFocusable(false);
        inputWohnId.setFocusable(false);

        saveProfileButton.setVisibility(View.GONE);
    }
}
