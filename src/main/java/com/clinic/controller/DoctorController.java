package com.clinic.controller;

import com.clinic.dao.DoctorDAO;
import com.clinic.model.Doctor;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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
import java.util.Optional;

public class DoctorController {

    @FXML private TextField searchField;
    @FXML private TableView<Doctor> table;
    @FXML private TableColumn<Doctor, Integer> colId;
    @FXML private TableColumn<Doctor, String> colFirstName;
    @FXML private TableColumn<Doctor, String> colLastName;
    @FXML private TableColumn<Doctor, String> colSpecialization;
    @FXML private TableColumn<Doctor, String> colPhone;
    @FXML private TableColumn<Doctor, String> colEmail;
    @FXML private Label statusLabel;

    private final DoctorDAO dao = new DoctorDAO();
    private final ObservableList<Doctor> doctors = FXCollections.observableArrayList();
    private FilteredList<Doctor> filtered;

    @FXML
    public void initialize() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFirstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colLastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        colSpecialization.setCellValueFactory(new PropertyValueFactory<>("specialization"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        filtered = new FilteredList<>(doctors, d -> true);
        table.setItems(filtered);
        searchField.textProperty().addListener((obs, o, v) -> {
            String s = v == null ? "" : v.toLowerCase();
            filtered.setPredicate(d ->
                s.isBlank() ||
                (d.getLastName() != null && d.getLastName().toLowerCase().contains(s)) ||
                (d.getFirstName() != null && d.getFirstName().toLowerCase().contains(s)) ||
                (d.getSpecialization() != null && d.getSpecialization().toLowerCase().contains(s))
            );
            updateStatus();
        });
        loadData();
    }

    private void loadData() {
        try {
            doctors.setAll(dao.findAll());
            updateStatus();
        } catch (SQLException e) {
            showError("Eroare la încărcarea medicilor: " + e.getMessage());
        }
    }

    private void updateStatus() {
        statusLabel.setText("Total: " + filtered.size() + " medici");
    }

    @FXML
    public void onAdd() { openDialog(null); }

    @FXML
    public void onEdit() {
        Doctor d = table.getSelectionModel().getSelectedItem();
        if (d == null) { showWarning("Selectați un medic."); return; }
        openDialog(d);
    }

    @FXML
    public void onDelete() {
        Doctor d = table.getSelectionModel().getSelectedItem();
        if (d == null) { showWarning("Selectați un medic."); return; }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmare ștergere");
        confirm.setHeaderText("Ștergeți medicul " + d.getFullName() + "?");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                dao.delete(d.getId());
                doctors.remove(d);
                updateStatus();
            } catch (SQLException e) {
                showError("Eroare la ștergere: " + e.getMessage());
            }
        }
    }

    @FXML
    public void onRefresh() {
        searchField.clear();
        loadData();
    }

    private void openDialog(Doctor doctor) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/clinic/doctor-dialog.fxml"));
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle(doctor == null ? "Adăugare Medic" : "Editare Medic");
            dialog.setScene(new Scene(loader.load()));

            DoctorDialogController ctrl = loader.getController();
            ctrl.setDoctor(doctor);
            ctrl.setOnSave(d -> {
                try {
                    if (doctor == null) {
                        dao.save(d);
                        doctors.add(d);
                    } else {
                        dao.update(d);
                        int i = doctors.indexOf(doctor);
                        if (i >= 0) doctors.set(i, d);
                    }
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

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }

    private void showWarning(String msg) {
        new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK).showAndWait();
    }
}
