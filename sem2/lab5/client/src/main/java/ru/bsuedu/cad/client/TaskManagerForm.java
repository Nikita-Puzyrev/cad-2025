package ru.bsuedu.cad.client;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.net.URI;
import java.time.Instant;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;

final class TaskManagerForm extends JFrame {
    private final ApiClient api;
    private final ApiClient.Account account;
    private final TaskTableModel model = new TaskTableModel();
    private final JTable table = new JTable(model);
    private final JTextArea details = textArea(6, 45);
    private final JLabel status = new JLabel(" ");
    private final JButton add = Ui.button("Добавить задачу");
    private final JButton refresh = Ui.button("Обновить");
    private final JButton delete = Ui.button("Удалить");
    private final JButton history = Ui.button("Журнал");
    private boolean busy;

    TaskManagerForm(ApiClient api, ApiClient.Account account, URI server) {
        super("Зоомагазин — Задачи");
        this.api = api;
        this.account = account;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        var content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(Ui.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(16, 18, 12, 18));
        var top = new JPanel(new BorderLayout(10, 8));
        top.setOpaque(false);
        var title = new JPanel(new GridLayout(0, 1, 0, 3));
        title.setOpaque(false);
        title.add(Ui.heading("Задачи магазина", 27));
        var accountName = new JLabel(account.username() + " · " + (account.moderator() ? "MODERATOR" : "USER"));
        accountName.setForeground(Ui.MUTED);
        title.add(accountName);
        top.add(title, BorderLayout.WEST);

        var actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        actions.setOpaque(false);
        actions.add(add);
        actions.add(refresh);
        if (account.moderator()) {
            actions.add(delete);
            actions.add(history);
        }
        var logout = Ui.button("Выйти");
        logout.addActionListener(event -> {
            new LoginForm(server).setVisible(true);
            dispose();
        });
        actions.add(logout);
        top.add(actions, BorderLayout.EAST);
        content.add(top, BorderLayout.NORTH);

        initializeTable();
        var split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(table), new JScrollPane(details));
        split.setResizeWeight(.72);
        split.setBorder(BorderFactory.createEmptyBorder());
        split.setDividerSize(7);
        content.add(split, BorderLayout.CENTER);
        var footer = new JPanel(new BorderLayout(5, 0));
        footer.setOpaque(false);
        var sortHelp = new JLabel("Нажми на заголовок столбца для сортировки");
        sortHelp.setForeground(Ui.MUTED);
        footer.add(status, BorderLayout.WEST);
        footer.add(sortHelp, BorderLayout.EAST);
        content.add(footer, BorderLayout.SOUTH);

        refresh.addActionListener(event -> reload());
        add.addActionListener(event -> createTask());
        delete.addActionListener(event -> deleteTask());
        history.addActionListener(event -> perform(api::history, this::showHistory));
        setContentPane(content);
        setMinimumSize(new Dimension(790, 500));
        setSize(1120, 660);
        setLocationRelativeTo(null);
        reload();
    }

    private void initializeTable() {
        table.setRowSorter(new TableRowSorter<>(model));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setRowHeight(30);
        table.setGridColor(Ui.LINE);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(210, 232, 216));
        table.setSelectionForeground(Ui.INK);
        table.getTableHeader().setReorderingAllowed(false);
        table.setDefaultRenderer(Instant.class, new DefaultTableCellRenderer() {
            @Override protected void setValue(Object value) {
                setText(value instanceof Instant time ? Ui.date(time.toString()) : "");
            }
        });
        int[] widths = {46, 280, 105, 90, 130, 155, 95};
        for (int index = 0; index < widths.length; index++) {
            table.getColumnModel().getColumn(index).setPreferredWidth(widths[index]);
        }
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                displaySelection();
                updateControls();
            }
        });
    }

    private ApiClient.TaskData selected() {
        int row = table.getSelectedRow();
        return row < 0 ? null : model.at(table.convertRowIndexToModel(row));
    }

    private void displaySelection() {
        var task = selected();
        if (task == null) {
            details.setText(model.getRowCount() == 0 ? "Задач пока нет." : "Выбери задачу, чтобы посмотреть описание и подзадачи.");
            return;
        }
        var text = new StringBuilder(task.title()).append("\n\n")
                .append(task.description().isBlank() ? "Описание отсутствует." : task.description())
                .append("\n\nПодзадачи (").append(task.subTasks().size()).append(")\n");
        if (task.subTasks().isEmpty()) {
            text.append("Подзадач пока нет.");
        }
        for (var subtask : task.subTasks()) {
            text.append(subtask.completed() ? "Выполнена — " : "Открыта — ").append(subtask.description()).append('\n');
        }
        details.setText(text.toString());
        details.setCaretPosition(0);
    }

    private void reload() {
        var old = selected();
        perform(api::list, entries -> {
            model.replace(entries);
            select(old == null ? -1 : old.id());
            ok("Задач: " + entries.size());
        });
    }

    private void createTask() {
        var title = new JTextField(35);
        var category = new JTextField("Общее", 35);
        var description = new JTextArea(4, 35);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        var priority = new JComboBox<>(ApiClient.Priority.values());
        priority.setSelectedItem(ApiClient.Priority.NORMAL);
        var fields = new Object[]{"Название", title, "Описание", new JScrollPane(description),
                "Категория", category, "Приоритет", priority};
        while (JOptionPane.showConfirmDialog(this, fields, "Новая задача", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String name = title.getText().strip();
            String group = category.getText().strip();
            String note = description.getText().strip();
            if (name.isEmpty() || name.length() > 120 || group.isEmpty() || group.length() > 60 || note.length() > 400) {
                JOptionPane.showMessageDialog(this, "Укажи название до 120 символов, категорию до 60 и описание до 400.",
                        "Проверь данные", JOptionPane.WARNING_MESSAGE);
                continue;
            }
            var draft = new ApiClient.Draft(name, note, (ApiClient.Priority) priority.getSelectedItem(), group);
            perform(() -> api.add(draft), task -> {
                model.add(task);
                select(task.id());
                ok("Задача добавлена.");
            });
            return;
        }
    }

    private void deleteTask() {
        var task = selected();
        if (task == null || !account.moderator()) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Удалить задачу «" + task.title() + "»?",
                "Удаление задачи", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            perform(() -> {
                api.delete(task.id());
                return task.id();
            }, id -> {
                model.remove(id);
                select(-1);
                ok("Задача удалена.");
            });
        }
    }

    private void showHistory(ApiClient.Audit audit) {
        var tabs = new JTabbedPane();
        var changes = textArea(17, 65);
        var logins = textArea(17, 65);
        var state = new StringBuilder();
        for (var change : audit.changes()) {
            state.append("Задача № ").append(change.taskId()).append(" · ").append(Ui.date(change.changedAt()))
                    .append("\nДо изменения\n").append(change.oldState() == null ? "—" : change.oldState())
                    .append("\nПосле изменения\n").append(change.newState() == null ? "—" : change.newState()).append("\n\n");
        }
        changes.setText(state.isEmpty() ? "Изменений пока нет." : state.toString());
        var visits = new StringBuilder();
        for (var entry : audit.logins()) {
            visits.append(Ui.date(entry.loggedAt())).append(" · ").append(entry.username())
                    .append(" · ").append(entry.ipAddress()).append('\n');
        }
        logins.setText(visits.isEmpty() ? "Входов пока нет." : visits.toString());
        changes.setCaretPosition(0);
        logins.setCaretPosition(0);
        tabs.addTab("Изменения задач", new JScrollPane(changes));
        tabs.addTab("Входы пользователей", new JScrollPane(logins));
        JOptionPane.showMessageDialog(this, tabs, "Журнал", JOptionPane.PLAIN_MESSAGE);
        ok("Задач: " + model.getRowCount());
    }

    private void select(long id) {
        for (int row = 0; row < model.getRowCount(); row++) {
            if (model.at(row).id() == id) {
                int view = table.convertRowIndexToView(row);
                table.setRowSelectionInterval(view, view);
                table.scrollRectToVisible(table.getCellRect(view, 0, true));
                return;
            }
        }
        if (model.getRowCount() > 0) {
            table.setRowSelectionInterval(0, 0);
        } else {
            displaySelection();
        }
    }

    private <T> void perform(Callable<T> request, Consumer<T> success) {
        busy = true;
        updateControls();
        ok("Подключение…");
        Ui.background(request, result -> {
            if (isDisplayable()) {
                busy = false;
                success.accept(result);
                updateControls();
            }
        }, error -> {
            if (isDisplayable()) {
                busy = false;
                updateControls();
                status.setForeground(Ui.ERROR);
                status.setText(Ui.message(error));
            }
        });
    }

    private void updateControls() {
        add.setEnabled(!busy);
        refresh.setEnabled(!busy);
        history.setEnabled(!busy && account.moderator());
        delete.setEnabled(!busy && account.moderator() && selected() != null);
    }

    private void ok(String message) {
        status.setForeground(Ui.MUTED);
        status.setText(message);
    }

    private static JTextArea textArea(int rows, int columns) {
        var area = new JTextArea(rows, columns);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setMargin(new java.awt.Insets(10, 13, 10, 13));
        area.setForeground(Ui.INK);
        return area;
    }
}
