package com.example;

import com.example.model.TaskDatabase;
import com.example.view.TodoView;
import com.example.vm.TaskViewModel;
import java.sql.SQLException;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) {
        try {
            var model = new TaskViewModel(new TaskDatabase("tasks.db"));
            Scene scene = new Scene(new TodoView(model), 660, 510);
            scene.getStylesheets().add(App.class.getResource("/style.css").toExternalForm());
            stage.setTitle("Мои задачи");
            stage.setScene(scene);
            stage.setMinWidth(610);
            stage.setMinHeight(420);
            stage.show();
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Не удалось открыть tasks.db. " + e.getMessage()).showAndWait();
        }
    }

    public static void main(String[] args) { launch(args); }
}
