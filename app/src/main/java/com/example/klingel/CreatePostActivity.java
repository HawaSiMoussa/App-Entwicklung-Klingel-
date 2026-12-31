package com.example.klingel;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class CreatePostActivity extends AppCompatActivity {

    private EditText inputTitle;
    private EditText inputDescription;
    private EditText inputLocation;
    private Spinner spinnerCategory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_post);

        inputTitle = findViewById(R.id.inputPostTitle);
        inputDescription = findViewById(R.id.inputPostDescription);
        inputLocation = findViewById(R.id.inputPostLocation);
        spinnerCategory = findViewById(R.id.spinnerPostCategory);
        Button buttonBack = findViewById(R.id.buttonBackHome);
        Button buttonSave = findViewById(R.id.buttonSavePost);

        String[] categories = {
                "Bitte auswählen",
                "Elektronische Geräte",
                "Schlüssel und Zugangsmittel",
                "Kleidung und Accessoires",
                "Dokumente und Karten",
                "Sonstiges / Alltagsgegenstände etc."
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                savePost();
            }
        });
    }

    private void savePost() {
        String title = inputTitle.getText().toString().trim();
        String description = inputDescription.getText().toString().trim();
        String location = inputLocation.getText().toString().trim();

        if (title.isEmpty() || description.isEmpty() || location.isEmpty()
                || spinnerCategory.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Bitte fülle alle Felder aus.", Toast.LENGTH_LONG).show();
            return;
        }

        Map<String, Object> post = new HashMap<>();
        post.put("Titel", title);
        post.put("Kategorie", spinnerCategory.getSelectedItem().toString());
        post.put("beschreibung", description);
        post.put("Adresse", location);
        post.put("userId", FirebaseAuth.getInstance().getCurrentUser().getUid());
        post.put("erstellt am", FieldValue.serverTimestamp());

        FirebaseFirestore.getInstance().collection("posts").add(post);

        Toast.makeText(this, "Dein Beitrag wurde erstellt!", Toast.LENGTH_LONG).show();
        finish();
    }
}