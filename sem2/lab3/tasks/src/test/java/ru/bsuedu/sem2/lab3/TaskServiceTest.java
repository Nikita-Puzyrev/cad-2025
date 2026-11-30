package ru.bsuedu.sem2.lab3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ru.bsuedu.sem2.lab3.model.Task;
import ru.bsuedu.sem2.lab3.repository.TaskRepository;
import ru.bsuedu.sem2.lab3.service.TaskService;

class TaskServiceTest {

    private TaskService taskService;

    @BeforeEach
    void setUp() {
        taskService = new TaskService(new TaskRepository());
    }

    @Test
    void addsTask() {
        taskService.addTask(new Task(null, "Новая задача", "Описание"));

        assertEquals(2, taskService.getAllTasks().size());
    }

    @Test
    void changesTaskStatus() {
        Long id = taskService.getAllTasks().get(0).getId();

        taskService.updateTaskStatus(id, true);

        assertTrue(taskService.getAllTasks().get(0).isCompleted());
    }
}
