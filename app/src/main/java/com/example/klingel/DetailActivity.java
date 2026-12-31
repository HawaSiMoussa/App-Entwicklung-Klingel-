package com.example.klingel;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

public class DetailActivity extends AppCompatActivity {

    private EditText editTitel;
    private EditText editBeschreibung;
    private EditText editAdresse;
    private DocumentReference postRef;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        editTitel = findViewById(R.id.editTitel);
        editBeschreibung = findViewById(R.id.editBeschreibung);
        editAdresse = findViewById(R.id.editAdresse);

        String postId = getIntent().getStringExtra("postId");
        postRef = FirebaseFirestore.getInstance().collection("posts").document(postId);
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        Button like = findViewById(R.id.buttonLike);
        Button merken = findViewById(R.id.buttonMerken);
        Button teilen = findViewById(R.id.buttonTeilen);
        Button speichern = findViewById(R.id.buttonSpeichern);
        Button loeschen = findViewById(R.id.buttonLoeschen);

        like.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                postRef.update("likes", FieldValue.arrayUnion(userId));
                zeige("Gefällt dir");
            }
        });

        merken.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                merkenUmschalten();
            }
        });

        teilen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_TEXT,
                        editTitel.getText() + " - " + editAdresse.getText());
                startActivity(Intent.createChooser(intent, "Beitrag teilen"));
            }
        });

        speichern.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                postRef.update("title", editTitel.getText().toString(),
                        "description", editBeschreibung.getText().toString(),
                        "location", editAdresse.getText().toString());
                zeige("Gespeichert");
            }
        });

        loeschen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loeschenFragen();
            }
        });

        laden();
    }

    private void laden() {
        postRef.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot post) {
                editTitel.setText(post.getString("title"));
                editBeschreibung.setText(post.getString("description"));
                editAdresse.setText(post.getString("location"));

                if (userId.equals(post.getString("userId"))) {
                    findViewById(R.id.bereichEigen).setVisibility(View.VISIBLE);
                } else {
                    editTitel.setEnabled(false);
                    editBeschreibung.setEnabled(false);
                    editAdresse.setEnabled(false);
                }
            }
        });
    }

    private void merkenUmschalten() {
        postRef.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot post) {
                java.util.List<?> liste = (java.util.List<?>) post.get("savedBy");

                if (liste != null && liste.contains(userId)) {
                    postRef.update("savedBy", FieldValue.arrayRemove(userId));
                    zeige("Nicht mehr gespeichert");
                } else {
                    postRef.update("savedBy", FieldValue.arrayUnion(userId));
                    zeige("Beitrag gespeichert");
                }
            }
        });
    }

    private void loeschenFragen() {
        new AlertDialog.Builder(this)
                .setTitle("Beitrag löschen?")
                .setNegativeButton("Nein", null)
                .setPositiveButton("Ja", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        postRef.delete();
                        finish();
                    }
                })
                .show();
    }

    private void zeige(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }
}