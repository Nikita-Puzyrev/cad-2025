package ru.bsuedu.sem2.lab2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ru.bsuedu.sem2.lab2.model.Task;
import ru.bsuedu.sem2.lab2.repository.TaskRepository;
import ru.bsuedu.sem2.lab2.service.TaskService;

class TaskServiceTest {

    private TaskService taskService;

    @BeforeEach
    void setUp() {
        taskService = new TaskService(new TaskRepository());
    }

    @Test
    void addsAndReturnsTask() {
        taskService.addTask(new Task(null, "Новая задача", "Описание"));

        assertEquals(2, taskService.getAllTasks().size());
        assertTrue(taskService.getAllTasks().stream()
                .anyMatch(task -> task.getTitle().equals("Новая задача")));
    }

    @Test
    void updatesCompletionStatus() {
        Long id = taskService.getAllTasks().get(0).getId();

        taskService.updateTaskStatus(id, true);

        assertTrue(taskService.getAllTasks().get(0).isCompleted());
    }

    @Test
    void deletesTask() {
        Long id = taskService.getAllTasks().get(0).getId();

        taskService.deleteTask(id);

        assertFalse(taskService.getAllTasks().stream()
                .anyMatch(task -> task.getId().equals(id)));
    }
}
