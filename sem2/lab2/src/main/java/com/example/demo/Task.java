package com.example.demo;

public class Task {

	private static long nextId = 1L;

	private final Long id;
	private String title;
	private String description;
	private volatile boolean completed;

	public Task() {
		this.id = generateId();
	}

	private static synchronized Long generateId() {
		return nextId++;
	}

	public Long getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public boolean isCompleted() {
		return completed;
	}

	public void setCompleted(boolean completed) {
		this.completed = completed;
	}

}
