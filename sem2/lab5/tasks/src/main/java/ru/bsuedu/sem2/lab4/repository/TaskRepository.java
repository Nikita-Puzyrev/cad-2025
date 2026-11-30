package ru.bsuedu.sem2.lab4.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.bsuedu.sem2.lab4.model.Task;

public interface TaskRepository extends JpaRepository<Task, Long> {
}
