package com.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        // ✅ Load your FXML file
    FXMLLoader fxmlLoader = new
    FXMLLoader(App.class.getResource("/MainView.fxml"));
    Scene scene = new Scene(fxmlLoader.load());

        // ✅ Window settings
        stage.setTitle("📚 Ceria Primary School Library System");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.setMinWidth(900);
        stage.setMinHeight(650);
        stage.centerOnScreen();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
