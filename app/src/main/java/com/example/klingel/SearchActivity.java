package com.example.klingel;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class SearchActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        EditText searchInput = findViewById(R.id.search_input);
        Button searchButton = findViewById(R.id.search_button);

        BottomNavigationView bottomNavigation =
                findViewById(R.id.bottom_navigation);

        bottomNavigation.setSelectedItemId(R.id.searchFragment);

        searchButton.setOnClickListener(v -> {
            String searchText =
                    searchInput.getText().toString().trim();

            if (searchText.isEmpty()) {
                searchInput.setError("Bitte gib einen Gegenstand ein.");
                searchInput.requestFocus();
                return;
            }

            Toast.makeText(
                    SearchActivity.this,
                    "Suchbegriff: " + searchText,
                    Toast.LENGTH_SHORT
            ).show();
        });

        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.homeFragment) {
                startActivity(new Intent(
                        SearchActivity.this,
                        MainActivity.class
                ));
                finish();
                return true;

            } else if (id == R.id.searchFragment) {
                return true;

            } else if (id == R.id.profileFragment) {
                startActivity(new Intent(
                        SearchActivity.this,
                        ProfileActivity.class
                ));
                finish();
                return true;
            }

            return false;
        });
    }
}
