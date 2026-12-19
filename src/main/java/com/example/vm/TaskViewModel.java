package com.example.vm;

import com.example.model.Task;
import com.example.model.TaskDatabase;
import java.sql.SQLException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

public final class TaskViewModel {
    private final TaskDatabase database;
    private final ObservableList<Task> tasks = FXCollections.observableArrayList();

    private final FilteredList<Task> visible = new FilteredList<>(tasks);

    public enum Filter {
        ALL("Все"), DONE("Выполненные"), OPEN("Невыполненные");

        private final String title;
        Filter(String title) { this.title = title; }
        @Override public String toString() { return title; }
    }

    public void setFilter(Filter filter) {
        visible.setPredicate(switch (filter) {
            case ALL -> null;
            case DONE -> Task::done;
            case OPEN -> task -> !task.done();
        });
    }

    public TaskViewModel(TaskDatabase database) throws SQLException {
        this.database = database;
        tasks.setAll(database.load());
    }

    public ObservableList<Task> tasks() {
        return FXCollections.unmodifiableObservableList(visible);
    }

    public void add(String title) throws SQLException {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Введите название задачи");
        tasks.add(database.add(title.strip()));
    }

    public void toggle(Task task) throws SQLException {
        int index = tasks.indexOf(task);
        if (index < 0) return;
        Task changed = new Task(task.id(), task.title(), !task.done());
        database.setDone(changed.id(), changed.done());
        tasks.set(index, changed);
    }

    public void delete(Task task) throws SQLException {
        if (task == null) throw new IllegalArgumentException("Выберите задачу для удаления");
        database.delete(task.id());
        tasks.remove(task);
    }
}
