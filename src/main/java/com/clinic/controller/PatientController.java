package com.clinic.controller;

import com.clinic.model.Patient;
import com.clinic.service.PatientService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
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
import java.util.Optional;

public class PatientController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> bloodTypeFilter;
    @FXML private TableView<Patient> table;
    @FXML private TableColumn<Patient, Integer> colId;
    @FXML private TableColumn<Patient, String> colFirstName;
    @FXML private TableColumn<Patient, String> colLastName;
    @FXML private TableColumn<Patient, LocalDate> colBirthDate;
    @FXML private TableColumn<Patient, String> colCnp;
    @FXML private TableColumn<Patient, String> colPhone;
    @FXML private TableColumn<Patient, String> colBloodType;
    @FXML private Label statusLabel;

    private final PatientService service = new PatientService();
    private FilteredList<Patient> filteredList;

    @FXML
    public void initialize() {
        setupColumns();
        setupFilters();
        loadData();
    }

    private void setupColumns() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFirstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colLastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        colBirthDate.setCellValueFactory(new PropertyValueFactory<>("birthDate"));
        colCnp.setCellValueFactory(new PropertyValueFactory<>("cnp"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colBloodType.setCellValueFactory(new PropertyValueFactory<>("bloodType"));

        colBirthDate.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toString());
            }
        });
    }

    private void setupFilters() {
        bloodTypeFilter.getItems().addAll("Toate", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");
        bloodTypeFilter.setValue("Toate");

        filteredList = service.getFilteredList();
        SortedList<Patient> sorted = service.getSortedList(filteredList);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);

        searchField.textProperty().addListener((obs, old, val) -> applyFilter());
        bloodTypeFilter.valueProperty().addListener((obs, old, val) -> applyFilter());
    }

    private void applyFilter() {
        String search = searchField.getText() == null ? "" : searchField.getText().toLowerCase();
        String bt = bloodTypeFilter.getValue();

        filteredList.setPredicate(p -> {
            boolean nameMatch = search.isBlank() ||
                (p.getFirstName() != null && p.getFirstName().toLowerCase().contains(search)) ||
                (p.getLastName() != null && p.getLastName().toLowerCase().contains(search)) ||
                (p.getCnp() != null && p.getCnp().contains(search));
            boolean btMatch = bt == null || bt.equals("Toate") ||
                bt.equals(p.getBloodType());
            return nameMatch && btMatch;
        });
        updateStatus();
    }

    private void loadData() {
        try {
            service.loadAll();
            updateStatus();
        } catch (SQLException e) {
            showError("Eroare la încărcarea pacienților: " + e.getMessage());
        }
    }

    private void updateStatus() {
        statusLabel.setText("Total: " + filteredList.size() + " pacienți");
    }

    @FXML
    public void onAdd() {
        openDialog(null);
    }

    @FXML
    public void onEdit() {
        Patient selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) { showWarning("Selectați un pacient pentru editare."); return; }
        openDialog(selected);
    }

    @FXML
    public void onDelete() {
        Patient selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) { showWarning("Selectați un pacient pentru ștergere."); return; }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmare ștergere");
        confirm.setHeaderText("Ștergeți pacientul " + selected.getFullName() + "?");
        confirm.setContentText("Această acțiune nu poate fi anulată.");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                service.delete(selected.getId());
                updateStatus();
            } catch (SQLException e) {
                showError("Eroare la ștergere: " + e.getMessage());
            }
        }
    }

    @FXML
    public void onRefresh() {
        searchField.clear();
        bloodTypeFilter.setValue("Toate");
        loadData();
    }

    private void openDialog(Patient patient) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/clinic/patient-dialog.fxml"));
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle(patient == null ? "Adăugare Pacient" : "Editare Pacient");
            dialog.setScene(new Scene(loader.load()));

            PatientDialogController ctrl = loader.getController();
            ctrl.setPatient(patient);
            ctrl.setOnSave(p -> {
                try {
                    if (patient == null) {
                        service.save(p);
                    } else {
                        service.update(p);
                    }
                    updateStatus();
                } catch (SQLException e) {
                    showError("Eroare la salvare: " + e.getMessage());
                }
            });

            dialog.showAndWait();
        } catch (IOException e) {
            showError("Eroare la deschiderea dialogului: " + e.getMessage());
        }
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Eroare");
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showWarning(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Atenție");
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
