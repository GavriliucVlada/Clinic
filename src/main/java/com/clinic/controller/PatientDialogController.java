package com.clinic.controller;

import com.clinic.model.Patient;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.function.Consumer;

public class PatientDialogController {

    @FXML private TextField tfFirstName;
    @FXML private TextField tfLastName;
    @FXML private DatePicker dpBirthDate;
    @FXML private TextField tfCnp;
    @FXML private TextField tfPhone;
    @FXML private TextField tfEmail;
    @FXML private TextArea taAddress;
    @FXML private ComboBox<String> cbBloodType;

    private Patient patient;
    private Consumer<Patient> onSave;

    @FXML
    public void initialize() {
        cbBloodType.getItems().addAll("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");
    }

    public void setPatient(Patient p) {
        this.patient = p;
        if (p != null) {
            tfFirstName.setText(p.getFirstName());
            tfLastName.setText(p.getLastName());
            dpBirthDate.setValue(p.getBirthDate());
            tfCnp.setText(p.getCnp());
            tfPhone.setText(p.getPhone());
            tfEmail.setText(p.getEmail());
            taAddress.setText(p.getAddress());
            cbBloodType.setValue(p.getBloodType());
        }
    }

    public void setOnSave(Consumer<Patient> onSave) {
        this.onSave = onSave;
    }

    @FXML
    public void onSave() {
        if (!validate()) return;

        Patient p = (patient != null) ? patient : new Patient();
        p.setFirstName(tfFirstName.getText().trim());
        p.setLastName(tfLastName.getText().trim());
        p.setBirthDate(dpBirthDate.getValue());
        p.setCnp(tfCnp.getText().trim());
        p.setPhone(tfPhone.getText().trim());
        p.setEmail(tfEmail.getText().trim());
        p.setAddress(taAddress.getText().trim());
        p.setBloodType(cbBloodType.getValue());

        if (onSave != null) onSave.accept(p);
        close();
    }

    @FXML
    public void onCancel() {
        close();
    }

    private boolean validate() {
        StringBuilder errors = new StringBuilder();
        if (tfFirstName.getText().trim().isEmpty()) errors.append("• Prenumele este obligatoriu\n");
        if (tfLastName.getText().trim().isEmpty()) errors.append("• Numele este obligatoriu\n");
        String cnp = tfCnp.getText().trim();
        if (!cnp.isEmpty() && cnp.length() != 13) errors.append("• CNP trebuie să aibă 13 cifre\n");

        if (!errors.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Date invalide");
            alert.setHeaderText("Corectați erorile:");
            alert.setContentText(errors.toString());
            alert.showAndWait();
            return false;
        }
        return true;
    }

    private void close() {
        ((Stage) tfFirstName.getScene().getWindow()).close();
    }
}
