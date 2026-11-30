package ru.bsuedu.sem2.lab4;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import ru.bsuedu.sem2.lab4.model.Task;
import ru.bsuedu.sem2.lab4.repository.TaskRepository;

@DataJpaTest
class TaskRepositoryTest {
    @Autowired
    private TaskRepository repository;

    @Test
    void savesAndReadsTaskFromDatabase() {
        Task saved = repository.save(new Task("Тест БД", "Проверка JPA"));
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId())).isPresent()
                .get().extracting(Task::getTitle).isEqualTo("Тест БД");
    }
}
