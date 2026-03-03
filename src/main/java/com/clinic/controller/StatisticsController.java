package com.clinic.controller;

import com.clinic.service.StatisticsService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class StatisticsController {

    @FXML private Label lblTotalPatients;
    @FXML private Label lblTotalAppointments;
    @FXML private Label lblAvgAppointments;
    @FXML private Label lblTotalRecords;

    @FXML private TableView<Map<String, Object>> tableTop5;
    @FXML private TableColumn<Map<String, Object>, String> colDoctorName;
    @FXML private TableColumn<Map<String, Object>, String> colSpecialization;
    @FXML private TableColumn<Map<String, Object>, Integer> colDoctorTotal;

    @FXML private TableView<Map<String, Object>> tableMonthly;
    @FXML private TableColumn<Map<String, Object>, String> colMonth;
    @FXML private TableColumn<Map<String, Object>, Integer> colMonthTotal;

    @FXML private TableView<Map<String, Object>> tableBloodType;
    @FXML private TableColumn<Map<String, Object>, String> colBloodType;
    @FXML private TableColumn<Map<String, Object>, Integer> colBloodTypeTotal;

    private final StatisticsService service = new StatisticsService();

    @FXML
    public void initialize() {
        setupColumns();
        loadData();
    }

    private void setupColumns() {
        tableTop5.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tableMonthly.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tableBloodType.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        colDoctorName.setCellValueFactory(cd -> new SimpleStringProperty((String) cd.getValue().get("doctor")));
        colSpecialization.setCellValueFactory(cd -> new SimpleStringProperty((String) cd.getValue().get("specialization")));
        colDoctorTotal.setCellValueFactory(cd -> new SimpleIntegerProperty((Integer) cd.getValue().get("total")).asObject());

        colMonth.setCellValueFactory(cd -> new SimpleStringProperty((String) cd.getValue().get("month")));
        colMonthTotal.setCellValueFactory(cd -> new SimpleIntegerProperty((Integer) cd.getValue().get("total")).asObject());

        colBloodType.setCellValueFactory(cd -> new SimpleStringProperty((String) cd.getValue().get("bloodType")));
        colBloodTypeTotal.setCellValueFactory(cd -> new SimpleIntegerProperty((Integer) cd.getValue().get("total")).asObject());
    }

    private void loadData() {
        try {
            lblTotalPatients.setText(String.valueOf(service.getTotalPatients()));
            lblTotalAppointments.setText(String.valueOf(service.getTotalAppointments()));
            lblAvgAppointments.setText(String.format("%.2f", service.getAvgAppointmentsPerPatient()));
            lblTotalRecords.setText(String.valueOf(service.getTotalMedicalRecords()));

            List<Map<String, Object>> top5 = service.getTop5DoctorsByAppointments();
            tableTop5.setItems(FXCollections.observableArrayList(top5));

            List<Map<String, Object>> monthly = service.getAppointmentsPerMonth();
            tableMonthly.setItems(FXCollections.observableArrayList(monthly));

            List<Map<String, Object>> bloodTypes = service.getPatientsByBloodType();
            tableBloodType.setItems(FXCollections.observableArrayList(bloodTypes));

        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Eroare la încărcarea statisticilor: " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    public void onRefresh() {
        loadData();
    }
}
