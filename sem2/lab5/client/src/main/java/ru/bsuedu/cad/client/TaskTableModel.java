package ru.bsuedu.cad.client;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

final class TaskTableModel extends AbstractTableModel {
    private static final String[] TITLES = {"ID", "Задача", "Состояние", "Приоритет", "Категория", "Создана", "Автор"};
    private static final Class<?>[] TYPES = {Long.class, String.class, String.class, ApiClient.Priority.class,
            String.class, Instant.class, String.class};
    private List<ApiClient.TaskData> entries = new ArrayList<>();

    void replace(List<ApiClient.TaskData> tasks) {
        entries = new ArrayList<>(tasks);
        fireTableDataChanged();
    }

    void add(ApiClient.TaskData task) {
        int next = entries.size();
        entries.add(task);
        fireTableRowsInserted(next, next);
    }

    void remove(long id) {
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).id() == id) {
                entries.remove(i);
                fireTableRowsDeleted(i, i);
                return;
            }
        }
    }

    ApiClient.TaskData at(int row) { return entries.get(row); }
    @Override public int getRowCount() { return entries.size(); }
    @Override public int getColumnCount() { return TITLES.length; }
    @Override public String getColumnName(int column) { return TITLES[column]; }
    @Override public Class<?> getColumnClass(int column) { return TYPES[column]; }

    @Override public Object getValueAt(int row, int column) {
        var task = at(row);
        return switch (column) {
            case 0 -> task.id();
            case 1 -> task.title();
            case 2 -> task.completed() ? "Выполнена" : "Открыта";
            case 3 -> task.priority();
            case 4 -> task.category();
            case 5 -> Instant.parse(task.createdAt());
            case 6 -> task.author();
            default -> throw new IndexOutOfBoundsException(column);
        };
    }
}
