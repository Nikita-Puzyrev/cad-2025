package ru.bsuedu.cad.mobile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public final class TaskManagerActivity extends AppCompatActivity {
    private final TaskAdapter adapter = new TaskAdapter();
    private TaskSession session;
    private TextView message;
    private Button refresh;
    private Call<List<Task>> request;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        session = TaskSession.active;
        if (session == null) {
            signOut();
            return;
        }
        setContentView(R.layout.activity_task_manager);
        TextView account = findViewById(R.id.account);
        account.setText(getString(R.string.account_label, session.username));
        message = findViewById(R.id.tasks_message);
        refresh = findViewById(R.id.refresh);
        refresh.setOnClickListener(view -> loadTasks());
        findViewById(R.id.sign_out).setOnClickListener(view -> signOut());
        RecyclerView list = findViewById(R.id.tasks);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);
        displayTasks(session.tasks);
    }

    private void loadTasks() {
        refresh.setEnabled(false);
        showMessage(getString(R.string.loading), false);
        request = session.loadTasks();
        request.enqueue(new Callback<>() {
            @Override public void onResponse(@NonNull Call<List<Task>> call, @NonNull Response<List<Task>> response) {
                if (call.isCanceled() || isFinishing()) return;
                refresh.setEnabled(true);
                if (response.isSuccessful() && response.body() != null) {
                    session.tasks = response.body();
                    displayTasks(session.tasks);
                } else {
                    showMessage(response.isSuccessful() ? getString(R.string.error_unexpected)
                            : RequestMessages.forStatus(TaskManagerActivity.this, response.code()), true);
                }
            }

            @Override public void onFailure(@NonNull Call<List<Task>> call, @NonNull Throwable error) {
                if (call.isCanceled() || isFinishing()) return;
                refresh.setEnabled(true);
                showMessage(getString(RequestMessages.forFailure(error)), true);
            }
        });
    }

    private void displayTasks(List<Task> tasks) {
        adapter.submitList(tasks);
        int open = (int) tasks.stream().filter(task -> !task.completed).count();
        showMessage(tasks.isEmpty() ? getString(R.string.empty_tasks)
                : getString(R.string.task_count, tasks.size(), open), false);
    }

    private void showMessage(String text, boolean error) {
        message.setTextColor(getColor(error ? R.color.alert : R.color.muted));
        message.setText(text);
    }

    private void signOut() {
        TaskSession.active = null;
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    @Override protected void onDestroy() {
        if (request != null) request.cancel();
        if (isFinishing() && TaskSession.active == session) TaskSession.active = null;
        super.onDestroy();
    }
}
