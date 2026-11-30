package com.example.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

public class TaskApiClient {

	private static final String BASE_URL = "http://localhost:8080";

	private final String username;
	private final String authHeader;
	private final ObjectMapper mapper = new ObjectMapper();

	public TaskApiClient(String username, String password) {
		this.username = username;
		this.authHeader = Base64.getEncoder()
				.encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));
	}

	public String getUsername() {
		return username;
	}

	public List<Task> getTasks() throws IOException {
		HttpURLConnection conn = (HttpURLConnection) URI.create(BASE_URL + "/api").toURL().openConnection();
		conn.setRequestMethod("GET");
		conn.setRequestProperty("Authorization", "Basic " + authHeader);
		conn.setRequestProperty("Accept", "application/json");
		conn.setConnectTimeout(5000);
		conn.setReadTimeout(5000);

		try {
			int responseCode = conn.getResponseCode();
			if (responseCode == HttpURLConnection.HTTP_UNAUTHORIZED) {
				throw new IOException("Неверный логин или пароль");
			}
			if (responseCode == HttpURLConnection.HTTP_FORBIDDEN) {
				throw new IOException("Недостаточно прав для просмотра задач");
			}
			if (responseCode != HttpURLConnection.HTTP_OK) {
				throw new IOException("Ошибка сервера: " + responseCode);
			}
			try (InputStream in = conn.getInputStream()) {
				return mapper.readValue(in, new TypeReference<List<Task>>() {});
			}
		} finally {
			conn.disconnect();
		}
	}

}
