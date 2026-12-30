package com.example.klingel;
import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.klingel.databinding.ActivityMainBinding;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ActivityMainBinding binding =
                ActivityMainBinding.inflate(getLayoutInflater());

        setContentView(binding.getRoot());

        BottomNavigationView bottomNavigation =
                findViewById(R.id.bottom_navigation);

        bottomNavigation.setSelectedItemId(R.id.homeFragment);

        bottomNavigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.homeFragment) {
                return true;

            } else if (id == R.id.searchFragment) {

                Intent intent = new Intent(
                        MainActivity.this,
                        SearchActivity.class
                );

                startActivity(intent);
                return true;

            } else if (id == R.id.profileFragment) {

                Intent intent = new Intent(
                        MainActivity.this,
                        ProfileActivity.class
                );

                startActivity(intent);
                return true;
            }

            return false;
        });
    }
}

