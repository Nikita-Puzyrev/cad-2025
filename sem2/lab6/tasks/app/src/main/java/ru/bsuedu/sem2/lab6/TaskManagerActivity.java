package ru.bsuedu.sem2.lab6;

import android.os.Bundle;
import android.util.Log;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class TaskManagerActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_manager);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        ProgressBar progress = findViewById(R.id.progress);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        String authHeader = getIntent().getStringExtra("authHeader");

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:8080/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        TaskApi api = retrofit.create(TaskApi.class);
        api.getTasks(authHeader).enqueue(new Callback<List<Task>>() {
            @Override
            public void onResponse(Call<List<Task>> call, Response<List<Task>> response) {
                progress.setVisibility(ProgressBar.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    recyclerView.setAdapter(new TaskAdapter(response.body()));
                } else {
                    Toast.makeText(TaskManagerActivity.this, "Ошибка авторизации: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<List<Task>> call, Throwable throwable) {
                progress.setVisibility(ProgressBar.GONE);
                Log.e("TaskManagerActivity", "Ошибка соединения с сервером", throwable);
                Toast.makeText(TaskManagerActivity.this, "Сервер недоступен", Toast.LENGTH_LONG).show();
            }
        });
    }
}
