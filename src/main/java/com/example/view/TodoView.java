package com.example.view;

import com.example.model.Task;
import com.example.vm.TaskViewModel;
import java.sql.SQLException;
import com.example.vm.TaskViewModel.Filter;
import javafx.beans.binding.Bindings;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;

public final class TodoView extends VBox {
    private final Label message = new Label();
    private final TaskViewModel model;

    public TodoView(TaskViewModel model) {
        super(14);
        this.model = model;
        Label heading = new Label("Мои задачи");
        heading.getStyleClass().add("heading");
        TextField input = new TextField();
        input.setPromptText("Название новой задачи");
        HBox.setHgrow(input, Priority.ALWAYS);
        Button add = new Button("Добавить");
        add.setId("add");
        add.setOnAction(e -> run(() -> {
            model.add(input.getText());
            input.clear();
            input.requestFocus();
        }));
        input.setOnAction(e -> add.fire());

        ListView<Task> list = new ListView<>(model.tasks());
        ToggleGroup group = new ToggleGroup();
        HBox filters = new HBox(6);
        filters.setAlignment(Pos.CENTER_LEFT);
        for (Filter filter : Filter.values()) {
            ToggleButton button = new ToggleButton(filter.toString());
            button.setId(filter.name());
            button.setToggleGroup(group);
            button.setSelected(filter == Filter.ALL);
            button.setOnAction(e -> {
                button.setSelected(true);
                model.setFilter(filter);
            });
            filters.getChildren().add(button);
        }
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label count = new Label();
        count.textProperty().bind(Bindings.size(list.getItems()).asString("Показано: %d"));
        filters.getChildren().addAll(spacer, count);
        list.setPlaceholder(new Label("Здесь пока нет задач"));
        list.setCellFactory(view -> new TaskCell());
        VBox.setVgrow(list, Priority.ALWAYS);
        message.setText("Нажмите на задачу, чтобы изменить её статус");
        message.setWrapText(true);
        getChildren().addAll(heading, new HBox(10, input, add), filters, list, message);
    }

    @FunctionalInterface
    private interface Command {
        void execute() throws SQLException;
    }

    private void run(Command command) {
        try {
            command.execute();
            message.setText("Нажмите на задачу, чтобы изменить её статус");
        } catch (IllegalArgumentException e) {
            message.setText(e.getMessage());
        } catch (SQLException e) {
            message.setText("Не удалось сохранить изменения. " + e.getMessage());
        }
    }

    private final class TaskCell extends ListCell<Task> {
        private final Label title = new Label();
        private final Label status = new Label();
        private final Button delete = new Button("Удалить");
        private final HBox row = new HBox(12, title, status, delete);

        TaskCell() {
            row.setAlignment(Pos.CENTER_LEFT);
            title.setMaxWidth(Double.MAX_VALUE);
            title.setMinWidth(0);
            HBox.setHgrow(title, Priority.ALWAYS);
            status.setMinWidth(Region.USE_PREF_SIZE);
            delete.setMinWidth(Region.USE_PREF_SIZE);
            delete.getStyleClass().add("delete");
            delete.setOnAction(e -> run(() -> model.delete(getItem())));
            setOnMouseClicked(e -> {
                if (isEmpty() || e.getButton() != MouseButton.PRIMARY) return;
                var target = e.getPickResult().getIntersectedNode();
                while (target != null && target != this) {
                    if (target == delete) return;
                    target = target.getParent();
                }
                run(() -> model.toggle(getItem()));
            });
        }

        @Override
        protected void updateItem(Task task, boolean empty) {
            super.updateItem(task, empty);
            setText(null);
            setGraphic(null);
            setStyle("");
            title.setText(null);
            status.setText(null);
            status.setStyle("");
            if (empty || task == null) return;
            title.setText(task.title());
            status.setText(task.done() ? "Выполнено" : "Не выполнено");
            status.setStyle(task.done()
                    ? "-fx-text-fill: #087344; -fx-background-color: #d9f6e8;"
                    : "-fx-text-fill: #b12435; -fx-background-color: #ffeaeb;");
            setGraphic(row);
        }
    }
}
