package org.ferfloo07.sistema_cobros;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("main.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 920, 640);
        stage.setTitle("Sistema de Cobros Nuestra Casa");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        // Esto cerrará la conexión cuando se cierre la aplicación
        DatabaseConnection.closeConnection();
    }

    public static void main(String[] args) {
        launch();
    }
}