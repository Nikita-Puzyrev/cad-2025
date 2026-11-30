package ru.bsuedu.sem2.lab6;

import android.content.Intent;
import android.os.Bundle;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        EditText username = findViewById(R.id.username);
        EditText password = findViewById(R.id.password);
        Button loginButton = findViewById(R.id.loginButton);
        loginButton.setOnClickListener(view -> {
            String credentials = username.getText().toString() + ":" + password.getText().toString();
            String encoded = Base64.encodeToString(credentials.getBytes(), Base64.NO_WRAP);
            Intent intent = new Intent(this, TaskManagerActivity.class);
            intent.putExtra("authHeader", "Basic " + encoded);
            startActivity(intent);
        });
    }
}
