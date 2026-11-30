package ru.bsuedu.cad.mobile;

import java.util.List;
import java.util.Collections;
import java.util.concurrent.TimeUnit;
import okhttp3.Credentials;
import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

final class TaskSession {
    private static final TaskApi API = new Retrofit.Builder().baseUrl("http://10.0.2.2:8085/")
            .client(new OkHttpClient.Builder().connectTimeout(5, TimeUnit.SECONDS)
                    .readTimeout(10, TimeUnit.SECONDS).followRedirects(false).followSslRedirects(false).build())
            .addConverterFactory(GsonConverterFactory.create()).build().create(TaskApi.class);
    static TaskSession active;

    final String username;
    private final String authorization;
    List<Task> tasks = Collections.emptyList();

    TaskSession(String username, String password) {
        this.username = username;
        authorization = Credentials.basic(username, password, java.nio.charset.StandardCharsets.UTF_8);
    }

    Call<List<Task>> loadTasks() {
        return API.getTasks(authorization);
    }
}
