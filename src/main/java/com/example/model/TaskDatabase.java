package com.example.model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class TaskDatabase {
    private final String url;

    public TaskDatabase(String file) throws SQLException {
        url = "jdbc:sqlite:" + file;
        try (Connection db = DriverManager.getConnection(url);
             PreparedStatement statement = db.prepareStatement("""
                 CREATE TABLE IF NOT EXISTS tasks (
                     id INTEGER PRIMARY KEY,
                     title TEXT NOT NULL,
                     done INTEGER NOT NULL DEFAULT 0 CHECK(done IN (0, 1))
                 )
                 """)) {
            statement.executeUpdate();
        }
    }

    public List<Task> load() throws SQLException {
        List<Task> tasks = new ArrayList<>();
        try (Connection db = DriverManager.getConnection(url);
             PreparedStatement query = db.prepareStatement("SELECT id, title, done FROM tasks ORDER BY id");
             ResultSet rows = query.executeQuery()) {
            while (rows.next()) {
                tasks.add(new Task(rows.getLong("id"), rows.getString("title"), rows.getBoolean("done")));
            }
        }
        return tasks;
    }

    public Task add(String title) throws SQLException {
        try (Connection db = DriverManager.getConnection(url);
             PreparedStatement insert = db.prepareStatement("INSERT INTO tasks(title) VALUES (?) RETURNING id")) {
            insert.setString(1, title);
            try (ResultSet row = insert.executeQuery()) {
                if (!row.next()) throw new SQLException("Не удалось получить номер задачи");
                return new Task(row.getLong(1), title, false);
            }
        }
    }

    public void setDone(long id, boolean done) throws SQLException {
        try (Connection db = DriverManager.getConnection(url);
             PreparedStatement update = db.prepareStatement("UPDATE tasks SET done = ? WHERE id = ?")) {
            update.setInt(1, done ? 1 : 0);
            update.setLong(2, id);
            if (update.executeUpdate() != 1) throw new SQLException("Задача не найдена");
        }
    }

    public void delete(long id) throws SQLException {
        try (Connection db = DriverManager.getConnection(url);
             PreparedStatement delete = db.prepareStatement("DELETE FROM tasks WHERE id = ?")) {
            delete.setLong(1, id);
            if (delete.executeUpdate() != 1) throw new SQLException("Задача не найдена");
        }
    }
}
