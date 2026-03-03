package com.clinic.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

import java.io.IOException;

public class MainController {

    @FXML private StackPane contentArea;
    @FXML private Button btnPatients;
    @FXML private Button btnDoctors;
    @FXML private Button btnAppointments;
    @FXML private Button btnMedicalRecords;
    @FXML private Button btnStatistics;
    @FXML private Button btnReports;

    @FXML
    public void initialize() {
        showPatients();
    }

    @FXML
    public void showPatients() {
        loadView("patient-view.fxml");
        setActive(btnPatients);
    }

    @FXML
    public void showDoctors() {
        loadView("doctor-view.fxml");
        setActive(btnDoctors);
    }

    @FXML
    public void showAppointments() {
        loadView("appointment-view.fxml");
        setActive(btnAppointments);
    }

    @FXML
    public void showMedicalRecords() {
        loadView("medical-record-view.fxml");
        setActive(btnMedicalRecords);
    }

    @FXML
    public void showStatistics() {
        loadView("statistics-view.fxml");
        setActive(btnStatistics);
    }

    @FXML
    public void showReports() {
        loadView("report-view.fxml");
        setActive(btnReports);
    }

    private void loadView(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/clinic/" + fxmlFile));
            Node view = loader.load();
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setActive(Button active) {
        Button[] all = {btnPatients, btnDoctors, btnAppointments, btnMedicalRecords, btnStatistics, btnReports};
        for (Button b : all) {
            b.getStyleClass().remove("nav-active");
        }
        if (active != null) active.getStyleClass().add("nav-active");
    }
}
