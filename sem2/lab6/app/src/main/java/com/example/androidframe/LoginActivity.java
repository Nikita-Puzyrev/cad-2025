package com.example.androidframe;
import android.content.Intent;
import android.os.Bundle;
import android.util.Base64;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
public class LoginActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        EditText u = findViewById(R.id.username);
        EditText p = findViewById(R.id.password);
        Button btn = findViewById(R.id.loginButton);
        btn.setOnClickListener(v -> {
            String token = Base64.encodeToString((u.getText().toString() + ":" + p.getText().toString()).getBytes(), Base64.NO_WRAP);
            Intent intent = new Intent(this, TaskManagerActivity.class);
            intent.putExtra("authHeader", token);
            startActivity(intent);
        });
    }
}
