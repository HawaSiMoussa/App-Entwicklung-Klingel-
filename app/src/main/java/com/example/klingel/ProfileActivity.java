package com.example.klingel;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_profile);

        // Öffnet die Einstellungen (Passwort zurücksetzen, Abmelden, Profil löschen)
        TextView settingsButton = findViewById(R.id.settingsButton);
        settingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        BottomNavigationView bottomNavigation =
                findViewById(R.id.bottom_navigation);

        bottomNavigation.setSelectedItemId(R.id.profileFragment);

        bottomNavigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.homeFragment) {

                Intent intent = new Intent(
                        ProfileActivity.this,
                        MainActivity.class
                );

                startActivity(intent);
                finish();
                return true;

            } else if (id == R.id.searchFragment) {

                Intent intent = new Intent(
                        ProfileActivity.this,
                        SearchActivity.class
                );

                startActivity(intent);
                finish();
                return true;

            } else if (id == R.id.profileFragment) {

                return true;
            }

            return false;
        });
    }
}
