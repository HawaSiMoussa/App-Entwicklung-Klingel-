
package com.example.klingel;
import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class SearchActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_search);

        BottomNavigationView bottomNavigation =
                findViewById(R.id.bottom_navigation);

        bottomNavigation.setSelectedItemId(R.id.searchFragment);

        bottomNavigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.homeFragment) {

                Intent intent = new Intent(
                        SearchActivity.this,
                        MainActivity.class
                );

                startActivity(intent);
                finish();
                return true;

            } else if (id == R.id.searchFragment) {

                return true;

            } else if (id == R.id.profileFragment) {

                Intent intent = new Intent(
                        SearchActivity.this,
                        ProfileActivity.class
                );

                startActivity(intent);
                finish();
                return true;
            }

            return false;
        });
    }
}

