package ru.bsuedu.sem2.lab4.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.bsuedu.sem2.lab4.model.Task;
import ru.bsuedu.sem2.lab4.repository.TaskRepository;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seedDatabase(TaskRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Task("Изучить PostgreSQL", "Проверить сохранение задач в базе данных"));
            }
        };
    }
}
