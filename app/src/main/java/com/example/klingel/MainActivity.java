
package com.example.klingel;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.klingel.databinding.ActivityMainBinding;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            startActivity(new Intent(MainActivity.this, StartActivity.class));
            finish();
            return;
        }

        ActivityMainBinding binding =
                ActivityMainBinding.inflate(getLayoutInflater());

        setContentView(binding.getRoot());

        // Button zum Erstellen eines Beitrags
        Button buttonCreatePost = findViewById(R.id.buttonCreatePost);

        buttonCreatePost.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(
                        MainActivity.this,
                        CreatePostActivity.class
                );

                startActivity(intent);
            }
        });

        // Navigation
        BottomNavigationView bottomNavigation =
                findViewById(R.id.bottom_navigation);

        bottomNavigation.setSelectedItemId(R.id.homeFragment);

        bottomNavigation.setOnItemSelectedListener(
                new BottomNavigationView.OnItemSelectedListener() {
                    @Override
                    public boolean onNavigationItemSelected(MenuItem item) {

                        int id = item.getItemId();

                        if (id == R.id.homeFragment) {
                            return true;

                        } else if (id == R.id.searchFragment) {

                            startActivity(new Intent(
                                    MainActivity.this,
                                    SearchActivity.class
                            ));

                            return true;

                        } else if (id == R.id.profileFragment) {

                            startActivity(new Intent(
                                    MainActivity.this,
                                    ProfileActivity.class
                            ));

                            return true;
                        }

                        return false;
                    }
                }
        );
    }
}
