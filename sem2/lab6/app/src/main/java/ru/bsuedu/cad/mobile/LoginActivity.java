package ru.bsuedu.cad.mobile;

import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public final class LoginActivity extends AppCompatActivity {
    private EditText username;
    private EditText password;
    private TextView message;
    private Button submit;
    private Call<List<Task>> request;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_login);
        username = findViewById(R.id.username);
        password = findViewById(R.id.password);
        message = findViewById(R.id.login_message);
        submit = findViewById(R.id.sign_in);
        submit.setOnClickListener(view -> signIn());
        password.setOnEditorActionListener((view, action, event) -> {
            if (action != EditorInfo.IME_ACTION_DONE) return false;
            if (submit.isEnabled()) signIn();
            return true;
        });
    }

    private void signIn() {
        String name = username.getText().toString().trim();
        String key = password.getText().toString();
        if (name.isEmpty() || name.contains(":") || key.isEmpty()) {
            showMessage(getString(R.string.credentials_required), true);
            return;
        }
        var session = new TaskSession(name, key);
        password.setText("");
        setLoading(true);
        showMessage(getString(R.string.checking), false);
        request = session.loadTasks();
        request.enqueue(new Callback<>() {
            @Override public void onResponse(@NonNull Call<List<Task>> call, @NonNull Response<List<Task>> response) {
                if (call.isCanceled() || isFinishing()) return;
                if (!response.isSuccessful() || response.body() == null) {
                    setLoading(false);
                    showMessage(response.isSuccessful() ? getString(R.string.error_unexpected)
                            : RequestMessages.forStatus(LoginActivity.this, response.code()), true);
                    return;
                }
                session.tasks = response.body();
                TaskSession.active = session;
                startActivity(new Intent(LoginActivity.this, TaskManagerActivity.class));
                finish();
            }

            @Override public void onFailure(@NonNull Call<List<Task>> call, @NonNull Throwable error) {
                if (call.isCanceled() || isFinishing()) return;
                setLoading(false);
                showMessage(getString(RequestMessages.forFailure(error)), true);
            }
        });
    }

    private void setLoading(boolean loading) {
        submit.setEnabled(!loading);
        username.setEnabled(!loading);
        password.setEnabled(!loading);
    }

    private void showMessage(String text, boolean error) {
        message.setTextColor(getColor(error ? R.color.alert : R.color.muted));
        message.setText(text);
    }

    @Override protected void onDestroy() {
        if (request != null) request.cancel();
        super.onDestroy();
    }
}
