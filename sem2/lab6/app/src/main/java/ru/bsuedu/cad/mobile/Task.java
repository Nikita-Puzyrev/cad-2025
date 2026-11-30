package ru.bsuedu.cad.mobile;

import java.util.List;

final class Task {
    long id;
    String title;
    String description;
    boolean completed;
    String priority;
    String category;
    String author;
    String createdAt;
    List<SubTask> subTasks;

    static final class SubTask {
        String description;
        boolean completed;
    }
}
