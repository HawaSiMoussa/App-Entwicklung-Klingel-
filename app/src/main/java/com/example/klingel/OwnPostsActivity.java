package com.example.klingel;

import android.os.Bundle;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

public class OwnPostsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_own_posts);
    }

    @Override
    protected void onResume() {
        super.onResume();

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        Query query = FirebaseFirestore.getInstance().collection("posts")
                .whereEqualTo("userId", userId);
        LinearLayout liste = findViewById(R.id.listePosts);
        PostListe.laden(this, query, liste, "");
    }
}