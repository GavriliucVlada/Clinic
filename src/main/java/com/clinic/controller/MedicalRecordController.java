package com.clinic.controller;

import com.clinic.dao.MedicalRecordDAO;
import com.clinic.model.MedicalRecord;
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
import java.time.LocalDate;
import java.util.Optional;

public class MedicalRecordController {

    @FXML private TextField searchField;
    @FXML private TableView<MedicalRecord> table;
    @FXML private TableColumn<MedicalRecord, Integer> colId;
    @FXML private TableColumn<MedicalRecord, String> colPatient;
    @FXML private TableColumn<MedicalRecord, String> colDoctor;
    @FXML private TableColumn<MedicalRecord, LocalDate> colDate;
    @FXML private TableColumn<MedicalRecord, String> colDiagnosis;
    @FXML private TableColumn<MedicalRecord, String> colTreatment;
    @FXML private Label statusLabel;

    private final MedicalRecordDAO dao = new MedicalRecordDAO();
    private final ObservableList<MedicalRecord> records = FXCollections.observableArrayList();
    private FilteredList<MedicalRecord> filtered;

    @FXML
    public void initialize() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colPatient.setCellValueFactory(new PropertyValueFactory<>("patientName"));
        colDoctor.setCellValueFactory(new PropertyValueFactory<>("doctorName"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("recordDate"));
        colDiagnosis.setCellValueFactory(new PropertyValueFactory<>("diagnosis"));
        colTreatment.setCellValueFactory(new PropertyValueFactory<>("treatment"));

        filtered = new FilteredList<>(records, r -> true);
        table.setItems(filtered);
        searchField.textProperty().addListener((obs, o, v) -> {
            String s = v == null ? "" : v.toLowerCase();
            filtered.setPredicate(r ->
                s.isBlank() ||
                (r.getPatientName() != null && r.getPatientName().toLowerCase().contains(s)) ||
                (r.getDiagnosis() != null && r.getDiagnosis().toLowerCase().contains(s))
            );
            updateStatus();
        });
        loadData();
    }

    private void loadData() {
        try {
            records.setAll(dao.findAll());
            updateStatus();
        } catch (SQLException e) {
            showError("Eroare la încărcare: " + e.getMessage());
        }
    }

    private void updateStatus() {
        statusLabel.setText("Total: " + filtered.size() + " fișe");
    }

    @FXML public void onAdd() { openDialog(null); }

    @FXML
    public void onEdit() {
        MedicalRecord r = table.getSelectionModel().getSelectedItem();
        if (r == null) { showWarning("Selectați o fișă."); return; }
        openDialog(r);
    }

    @FXML
    public void onDelete() {
        MedicalRecord r = table.getSelectionModel().getSelectedItem();
        if (r == null) { showWarning("Selectați o fișă."); return; }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Ștergeți fișa medicală?", ButtonType.OK, ButtonType.CANCEL);
        confirm.showAndWait().filter(bt -> bt == ButtonType.OK).ifPresent(bt -> {
            try {
                dao.delete(r.getId());
                records.remove(r);
                updateStatus();
            } catch (SQLException e) {
                showError("Eroare la ștergere: " + e.getMessage());
            }
        });
    }

    @FXML
    public void onRefresh() {
        searchField.clear();
        loadData();
    }

    private void openDialog(MedicalRecord record) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/clinic/medical-record-dialog.fxml"));
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle(record == null ? "Adăugare Fișă" : "Editare Fișă");
            dialog.setScene(new Scene(loader.load()));

            MedicalRecordDialogController ctrl = loader.getController();
            ctrl.setRecord(record);
            ctrl.setOnSave(r -> {
                try {
                    if (record == null) { dao.save(r); records.add(r); }
                    else { dao.update(r); int i = records.indexOf(record); if (i >= 0) records.set(i, r); }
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
