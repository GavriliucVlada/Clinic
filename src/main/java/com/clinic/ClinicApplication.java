package com.clinic;

import com.clinic.dao.DatabaseManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class ClinicApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        DatabaseManager.getInstance().initializeDatabase();

        FXMLLoader fxmlLoader = new FXMLLoader(ClinicApplication.class.getResource("main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1100, 700);
        stage.setTitle("Clinică – Registru Pacienți");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }
}
