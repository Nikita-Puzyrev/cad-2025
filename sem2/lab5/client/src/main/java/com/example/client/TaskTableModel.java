package com.example.client;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class TaskTableModel extends AbstractTableModel {

	private static final String[] COLUMNS = {"№", "Название", "Описание", "Статус"};

	private List<Task> tasks = new ArrayList<>();

	public void setTasks(List<Task> tasks) {
		this.tasks = new ArrayList<>(tasks);
		fireTableDataChanged();
	}

	@Override
	public int getRowCount() {
		return tasks.size();
	}

	@Override
	public int getColumnCount() {
		return COLUMNS.length;
	}

	@Override
	public String getColumnName(int column) {
		return COLUMNS[column];
	}

	@Override
	public Class<?> getColumnClass(int column) {
		return column == 0 ? Long.class : String.class;
	}

	@Override
	public Object getValueAt(int row, int column) {
		Task task = tasks.get(row);
		return switch (column) {
			case 0 -> task.getId();
			case 1 -> task.getTitle();
			case 2 -> task.getDescription();
			default -> task.isCompleted() ? "Выполнена" : "В работе";
		};
	}

}
