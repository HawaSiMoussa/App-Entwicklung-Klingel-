package com.example.klingel;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.firestore.FirebaseFirestore;

public class SearchActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        final EditText searchInput = findViewById(R.id.search_input);
        Button searchButton = findViewById(R.id.search_button);

        BottomNavigationView bottomNavigation = findViewById(R.id.bottom_navigation);
        bottomNavigation.setSelectedItemId(R.id.searchFragment);

        searchButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String suchText = searchInput.getText().toString().trim();

                if (suchText.isEmpty()) {
                    searchInput.setError("Bitte gib einen Gegenstand ein.");
                    return;
                }

                LinearLayout liste = findViewById(R.id.listePosts);
                PostListe.laden(SearchActivity.this,
                        FirebaseFirestore.getInstance().collection("posts"),
                        liste, suchText);
            }
        });

        bottomNavigation.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(MenuItem item) {
                int id = item.getItemId();

                if (id == R.id.addFragment) {
                    startActivity(new Intent(SearchActivity.this, CreatePostActivity.class));
                    return false;
                } else if (id == R.id.homeFragment) {
                    startActivity(new Intent(SearchActivity.this, MainActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.searchFragment) {
                    return true;
                } else if (id == R.id.profileFragment) {
                    startActivity(new Intent(SearchActivity.this, ProfileActivity.class));
                    finish();
                    return true;
                }
                return false;
            }
        });
    }
}