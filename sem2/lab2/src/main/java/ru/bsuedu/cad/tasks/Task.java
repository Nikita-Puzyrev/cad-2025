package ru.bsuedu.cad.tasks;

import java.time.LocalDate;
import java.util.List;

public record Task(long id, String title, String description, String category, LocalDate dueDate,
                   boolean completed, List<String> comments) {
    public Task {
        comments = List.copyOf(comments);
    }
}
