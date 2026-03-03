package com.clinic.controller;

import com.clinic.dao.DoctorDAO;
import com.clinic.model.Appointment;
import com.clinic.model.Doctor;
import com.clinic.service.AppointmentService;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public class AppointmentController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private DatePicker dateFrom;
    @FXML private DatePicker dateTo;
    @FXML private TableView<Appointment> table;
    @FXML private TableColumn<Appointment, Integer> colId;
    @FXML private TableColumn<Appointment, String> colPatient;
    @FXML private TableColumn<Appointment, String> colDoctor;
    @FXML private TableColumn<Appointment, LocalDate> colDate;
    @FXML private TableColumn<Appointment, LocalTime> colTime;
    @FXML private TableColumn<Appointment, String> colType;
    @FXML private TableColumn<Appointment, String> colStatus;
    @FXML private Label statusLabel;

    private final AppointmentService service = new AppointmentService();
    private FilteredList<Appointment> filtered;

    @FXML
    public void initialize() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colPatient.setCellValueFactory(new PropertyValueFactory<>("patientName"));
        colDoctor.setCellValueFactory(new PropertyValueFactory<>("doctorName"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("appointmentDate"));
        colTime.setCellValueFactory(new PropertyValueFactory<>("appointmentTime"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        statusFilter.getItems().addAll("Toate", "Programat", "Confirmat", "Anulat", "Finalizat");
        statusFilter.setValue("Toate");

        filtered = service.getFilteredList();
        table.setItems(filtered);

        searchField.textProperty().addListener((obs, o, v) -> applyFilter());
        statusFilter.valueProperty().addListener((obs, o, v) -> applyFilter());

        loadData();
    }

    private void applyFilter() {
        String s = searchField.getText() == null ? "" : searchField.getText().toLowerCase();
        String status = statusFilter.getValue();
        LocalDate from = dateFrom.getValue();
        LocalDate to = dateTo.getValue();

        filtered.setPredicate(a -> {
            boolean nameMatch = s.isBlank() ||
                (a.getPatientName() != null && a.getPatientName().toLowerCase().contains(s)) ||
                (a.getDoctorName() != null && a.getDoctorName().toLowerCase().contains(s));
            boolean statusMatch = status == null || status.equals("Toate") || status.equals(a.getStatus());
            boolean dateMatch = true;
            if (from != null && a.getAppointmentDate() != null) dateMatch = !a.getAppointmentDate().isBefore(from);
            if (to != null && a.getAppointmentDate() != null) dateMatch = dateMatch && !a.getAppointmentDate().isAfter(to);
            return nameMatch && statusMatch && dateMatch;
        });
        updateStatus();
    }

    private void loadData() {
        try {
            service.loadAll();
            updateStatus();
        } catch (SQLException e) {
            showError("Eroare la încărcare: " + e.getMessage());
        }
    }

    private void updateStatus() {
        statusLabel.setText("Total: " + filtered.size() + " programări");
    }

    @FXML public void onAdd() { openDialog(null); }

    @FXML
    public void onEdit() {
        Appointment a = table.getSelectionModel().getSelectedItem();
        if (a == null) { showWarning("Selectați o programare."); return; }
        openDialog(a);
    }

    @FXML
    public void onDelete() {
        Appointment a = table.getSelectionModel().getSelectedItem();
        if (a == null) { showWarning("Selectați o programare."); return; }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmare ștergere");
        confirm.setHeaderText("Ștergeți programarea?");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                service.delete(a.getId());
                updateStatus();
            } catch (SQLException e) {
                showError("Eroare la ștergere: " + e.getMessage());
            }
        }
    }

    @FXML
    public void onRefresh() {
        searchField.clear();
        statusFilter.setValue("Toate");
        dateFrom.setValue(null);
        dateTo.setValue(null);
        loadData();
    }

    @FXML
    public void onFilter() {
        applyFilter();
    }

    private void openDialog(Appointment appointment) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/clinic/appointment-dialog.fxml"));
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle(appointment == null ? "Adăugare Programare" : "Editare Programare");
            dialog.setScene(new Scene(loader.load()));

            AppointmentDialogController ctrl = loader.getController();
            ctrl.setAppointment(appointment);
            ctrl.setOnSave(a -> {
                try {
                    if (appointment == null) service.save(a);
                    else service.update(a);
                    updateStatus();
                } catch (SQLException e) {
                    showError("Eroare la salvare: " + e.getMessage());
                }
            });
            dialog.showAndWait();
        } catch (IOException e) {
            showError("Eroare dialog: " + e.getMessage());
        }
    }

    private void showError(String msg) { new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait(); }
    private void showWarning(String msg) { new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK).showAndWait(); }
}
