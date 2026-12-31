package com.example.klingel;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class StartActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            startActivity(new Intent(StartActivity.this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_start);

        Button loginButton = findViewById(R.id.button_to_login);
        Button registerButton = findViewById(R.id.button_to_register);

        loginButton.setOnClickListener(v ->
                startActivity(new Intent(StartActivity.this, LoginActivity.class)));

        registerButton.setOnClickListener(v ->
                startActivity(new Intent(StartActivity.this, RegisterActivity.class)));
    }
}
