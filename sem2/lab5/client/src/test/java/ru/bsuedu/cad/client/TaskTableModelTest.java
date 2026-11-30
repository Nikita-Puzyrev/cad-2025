package ru.bsuedu.cad.client;

import java.util.List;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.TableRowSorter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TaskTableModelTest {
    @Test
    void sortsDatesAndPrioritiesByValueAndKeepsTheSelectedTaskIdentity() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var model = new TaskTableModel();
            model.replace(List.of(task(9,"2026-11-30T12:00:00Z", ApiClient.Priority.HIGH),
                    task(10,"2026-11-30T12:00:00.100Z", ApiClient.Priority.LOW),
                    task(11,"2026-11-30T11:59:00Z", ApiClient.Priority.NORMAL)));
            var table = new JTable(model);
            table.setRowSorter(new TableRowSorter<>(model));
            table.getRowSorter().toggleSortOrder(5);
            assertEquals(11L, model.at(table.convertRowIndexToModel(0)).id());
            assertEquals(9L, model.at(table.convertRowIndexToModel(1)).id());
            table.getRowSorter().toggleSortOrder(3);
            int selected = table.convertRowIndexToModel(0);
            assertEquals(10L, model.at(selected).id());
            model.remove(model.at(selected).id());
            assertEquals(11L, model.at(table.convertRowIndexToModel(0)).id());
        });
    }

    private ApiClient.TaskData task(long id, String date, ApiClient.Priority priority) {
        return new ApiClient.TaskData(id, "Задача " + id, "Описание", false, date,
                priority, "Общее", "user", List.of());
    }
}
