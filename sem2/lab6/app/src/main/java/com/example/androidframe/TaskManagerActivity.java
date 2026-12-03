package com.example.androidframe;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;
import java.util.List;
import retrofit2.*;
import retrofit2.converter.gson.GsonConverterFactory;
public class TaskManagerActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_manager);
        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        String authHeader = getIntent().getStringExtra("authHeader");
        Retrofit retrofit = new Retrofit.Builder().baseUrl("http://10.0.2.2:8080/").addConverterFactory(GsonConverterFactory.create()).build();
        retrofit.create(TaskApi.class).getTasks("Basic " + authHeader).enqueue(new Callback<List<Task>>() {
            @Override
            public void onResponse(Call<List<Task>> call, Response<List<Task>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    rv.setAdapter(new TaskAdapter(response.body()));
                }
            }
            @Override
            public void onFailure(Call<List<Task>> call, Throwable t) {}
        });
    }
}
