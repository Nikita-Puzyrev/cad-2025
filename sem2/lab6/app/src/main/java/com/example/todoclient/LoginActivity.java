package com.example.todoclient;

import android.content.Intent;
import android.os.Bundle;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.nio.charset.StandardCharsets;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        EditText usernameField = findViewById(R.id.username);
        EditText passwordField = findViewById(R.id.password);
        Button loginButton = findViewById(R.id.loginButton);

        loginButton.setOnClickListener(v -> {
            String username = usernameField.getText().toString().trim();
            String password = passwordField.getText().toString();
            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, R.string.empty_credentials, Toast.LENGTH_SHORT).show();
                return;
            }

            byte[] credentials = (username + ":" + password).getBytes(StandardCharsets.UTF_8);
            String encodedAuth = Base64.encodeToString(credentials, Base64.NO_WRAP);

            Intent intent = new Intent(LoginActivity.this, TaskManagerActivity.class);
            intent.putExtra("authHeader", encodedAuth);
            startActivity(intent);
        });
    }

}
