package ru.bsuedu.cad.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.List;

final class ApiClient {
    private static final ObjectMapper JSON = new ObjectMapper();
    private final URI base;
    private final String authorization;
    private final HttpClient http = HttpClient.newBuilder().cookieHandler(new CookieManager())
            .connectTimeout(Duration.ofSeconds(4)).followRedirects(HttpClient.Redirect.NEVER).build();

    ApiClient(URI base, String username, char[] password) {
        this.base = base;
        authorization = "Basic " + Base64.getEncoder().encodeToString(
                (username + ":" + new String(password)).getBytes(StandardCharsets.UTF_8));
    }

    Account signIn() throws IOException, InterruptedException {
        return JSON.readValue(send(mutation("/api/sign-in").POST(HttpRequest.BodyPublishers.noBody()), 200), Account.class);
    }

    List<TaskData> list() throws IOException, InterruptedException {
        return JSON.readValue(send(request("/api").GET(), 200), new TypeReference<>() { });
    }

    TaskData add(Draft draft) throws IOException, InterruptedException {
        var builder = mutation("/api").header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(draft), StandardCharsets.UTF_8));
        return JSON.readValue(send(builder, 201), TaskData.class);
    }

    void delete(long id) throws IOException, InterruptedException {
        send(mutation("/api/" + id).DELETE(), 204);
    }

    Audit history() throws IOException, InterruptedException {
        return JSON.readValue(send(request("/api/history").GET(), 200), Audit.class);
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(base.resolve(path)).timeout(Duration.ofSeconds(12))
                .header("Authorization", authorization).header("Accept", "application/json");
    }

    private HttpRequest.Builder mutation(String path) throws IOException, InterruptedException {
        Token token = JSON.readValue(send(request("/api/csrf").GET(), 200), Token.class);
        return request(path).header(token.headerName(), token.token());
    }

    private String send(HttpRequest.Builder builder, int expected) throws IOException, InterruptedException {
        var response = http.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() != expected) {
            throw new RequestException(response.statusCode());
        }
        return response.body();
    }

    static class RequestException extends IOException {
        private final int status;

        RequestException(int status) {
            super(switch (status) {
                case 400 -> "Сервер отклонил данные задачи (400).";
                case 401 -> "Неверный логин или пароль (401).";
                case 403 -> "У этой учётной записи нет доступа к операции (403).";
                case 404 -> "Задача уже недоступна на сервере (404). Обновите список.";
                default -> "Сервер вернул HTTP " + status + ".";
            });
            this.status = status;
        }

        int status() { return status; }
    }

    record Token(String headerName, String token) { }
    record Account(String username, boolean moderator) { }
    record Draft(String title, String description, Priority priority, String category) { }
    record SubTaskData(long id, String description, boolean completed) { }
    record TaskData(long id, String title, String description, boolean completed, String createdAt,
                    Priority priority, String category, String author, List<SubTaskData> subTasks) { }
    record Login(String username, String loggedAt, String ipAddress) { }
    record Change(long taskId, String changedAt, String oldState, String newState) { }
    record Audit(List<Change> changes, List<Login> logins) { }

    enum Priority {
        LOW("Низкий"), NORMAL("Обычный"), HIGH("Высокий");

        private final String label;

        Priority(String label) { this.label = label; }

        @Override public String toString() { return label; }
    }
}
