package com.example.klingel;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.util.HashMap;
import java.util.Map;

public class CreatePostActivity extends AppCompatActivity {

    private EditText inputPostTitle;
    private EditText inputPostDescription;
    private EditText inputPostLocation;

    private Spinner spinnerPostCategory;

    private Button buttonSelectPhoto;
    private Button buttonSavePost;
    private Button buttonBackHome;
    private TextView textPhotoName;

    private FirebaseFirestore db;
    private FirebaseStorage storage;

    private Uri selectedPhotoUri;

    private ActivityResultLauncher<String> photoPickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_create_post);
        buttonBackHome = findViewById(R.id.buttonBackHome);

        buttonBackHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();

        inputPostTitle = findViewById(R.id.inputPostTitle);
        inputPostDescription = findViewById(R.id.inputPostDescription);
        inputPostLocation = findViewById(R.id.inputPostLocation);

        spinnerPostCategory = findViewById(R.id.spinnerPostCategory);

        buttonSelectPhoto = findViewById(R.id.buttonSelectPhoto);
        buttonSavePost = findViewById(R.id.buttonSavePost);

        textPhotoName = findViewById(R.id.textPhotoName);

        String[] categories = {
                "Bitte auswählen",
                "Elektronische Geräte",
                "Schlüssel und Zugangsmittel",
                "Kleidung und Accessoires",
                "Dokumente und Karten",
                "Sonstiges / Alltagsgegenstände etc."
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerPostCategory.setAdapter(adapter);

        photoPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                new androidx.activity.result.ActivityResultCallback<Uri>() {
                    @Override
                    public void onActivityResult(Uri uri) {

                        if (uri != null) {
                            selectedPhotoUri = uri;
                            textPhotoName.setText("Foto ausgewählt");
                        }
                    }
                }
        );

        buttonSelectPhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                photoPickerLauncher.launch("image/*");
            }
        });

        buttonSavePost.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                savePost();
            }
        });
    }

    private void savePost() {

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            Toast.makeText(this,
                    "Bitte melde dich zuerst an.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String title = inputPostTitle.getText().toString().trim();

        String category = spinnerPostCategory.getSelectedItem().toString();

        String description = inputPostDescription.getText().toString().trim();

        String location = inputPostLocation.getText().toString().trim();

        if (title.isEmpty()
                || spinnerPostCategory.getSelectedItemPosition() == 0
                || description.isEmpty()
                || location.isEmpty()
                || selectedPhotoUri == null) {

            Toast.makeText(this,
                    "Bitte fülle alle Felder aus und wähle ein Foto.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        buttonSavePost.setEnabled(false);

        StorageReference photoReference = storage.getReference()
                .child("posts")
                .child(user.getUid())
                .child(String.valueOf(System.currentTimeMillis()));

        photoReference.putFile(selectedPhotoUri)
                .addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                    @Override
                    public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {

                        photoReference.getDownloadUrl()
                                .addOnSuccessListener(new OnSuccessListener<Uri>() {
                                    @Override
                                    public void onSuccess(Uri photoUri) {

                                        savePostToFirestore(
                                                user.getUid(),
                                                title,
                                                category,
                                                description,
                                                location,
                                                photoUri.toString()
                                        );
                                    }
                                })
                                .addOnFailureListener(new OnFailureListener() {
                                    @Override
                                    public void onFailure(Exception error) {

                                        buttonSavePost.setEnabled(true);

                                        Toast.makeText(CreatePostActivity.this,
                                                "Foto konnte nicht geladen werden.",
                                                Toast.LENGTH_LONG).show();
                                    }
                                });
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(Exception error) {

                        buttonSavePost.setEnabled(true);

                        Toast.makeText(CreatePostActivity.this,
                                "Foto konnte nicht hochgeladen werden.",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void savePostToFirestore(
            String userId,
            String title,
            String category,
            String description,
            String location,
            String photoUrl) {

        Map<String, Object> post = new HashMap<>();

        post.put("title", title);
        post.put("category", category);
        post.put("description", description);
        post.put("location", location);
        post.put("photoUrl", photoUrl);
        post.put("userId", userId);
        post.put("createdAt", FieldValue.serverTimestamp());

        db.collection("posts")
                .add(post)
                .addOnSuccessListener(new OnSuccessListener<com.google.firebase.firestore.DocumentReference>() {
                    @Override
                    public void onSuccess(com.google.firebase.firestore.DocumentReference documentReference) {

                        Toast.makeText(CreatePostActivity.this,
                                "Dein Beitrag wurde erfolgreich erstellt!",
                                Toast.LENGTH_LONG).show();

                        finish();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(Exception error) {

                        buttonSavePost.setEnabled(true);

                        Toast.makeText(CreatePostActivity.this,
                                "Beitrag konnte nicht gespeichert werden.",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
