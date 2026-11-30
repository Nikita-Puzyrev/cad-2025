package ru.bsuedu.cad.lab;

import jakarta.persistence.*;
import java.time.Instant;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "task_history")
public class TaskHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, updatable = false)
    private Instant changedAt;
    @Column(nullable = false, updatable = false)
    private long taskId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "live_task_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Task liveTask;
    @Column(columnDefinition = "text", updatable = false)
    private String oldState;
    @Column(columnDefinition = "text", updatable = false)
    private String newState;

    protected TaskHistory() {
    }

    TaskHistory(Task task, String oldState, String newState) {
        this.liveTask = newState == null ? null : task;
        this.taskId = task.getId();
        this.changedAt = Instant.now();
        this.oldState = oldState;
        this.newState = newState;
    }

    public Long getId() { return id; }
    public long getTaskId() { return taskId; }
    public Instant getChangedAt() { return changedAt; }
    public String getOldState() { return oldState; }
    public String getNewState() { return newState; }
}
