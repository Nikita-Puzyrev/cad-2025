package com.example.demo;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "task_history")
public class TaskHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "changed_at", nullable = false)
	private LocalDateTime changedAt;

	@Column(name = "old_state", length = 1024)
	private String oldState;

	@Column(name = "new_state", length = 1024)
	private String newState;

	@ManyToOne(optional = false)
	@JoinColumn(name = "task_id")
	private Task task;

	public TaskHistory() {
	}

	public TaskHistory(Task task, String oldState, String newState) {
		this.task = task;
		this.oldState = oldState;
		this.newState = newState;
		this.changedAt = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public LocalDateTime getChangedAt() {
		return changedAt;
	}

	public String getOldState() {
		return oldState;
	}

	public String getNewState() {
		return newState;
	}

	public Task getTask() {
		return task;
	}

}
