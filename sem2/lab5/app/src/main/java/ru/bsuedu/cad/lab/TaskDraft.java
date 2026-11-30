package ru.bsuedu.cad.lab;

public record TaskDraft(String title, String description, Priority priority, String category) {
    public static final String ERROR = "Укажите название до 120 символов, описание до 400 и категорию до 60.";

    public TaskDraft {
        title = title == null ? "" : title.strip();
        description = description == null ? "" : description.strip();
        priority = priority == null ? Priority.NORMAL : priority;
        category = category == null ? "Общее" : category.strip();
    }

    public boolean isValid() {
        return !title.isEmpty() && title.length() <= 120 && description.length() <= 400
                && !category.isEmpty() && category.length() <= 60;
    }
}
