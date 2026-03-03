package com.clinic.controller;

import com.clinic.model.Doctor;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.function.Consumer;

public class DoctorDialogController {

    @FXML private TextField tfFirstName;
    @FXML private TextField tfLastName;
    @FXML private TextField tfSpecialization;
    @FXML private TextField tfPhone;
    @FXML private TextField tfEmail;

    private Doctor doctor;
    private Consumer<Doctor> onSave;

    public void setDoctor(Doctor d) {
        this.doctor = d;
        if (d != null) {
            tfFirstName.setText(d.getFirstName());
            tfLastName.setText(d.getLastName());
            tfSpecialization.setText(d.getSpecialization());
            tfPhone.setText(d.getPhone());
            tfEmail.setText(d.getEmail());
        }
    }

    public void setOnSave(Consumer<Doctor> onSave) {
        this.onSave = onSave;
    }

    @FXML
    public void onSave() {
        if (tfFirstName.getText().trim().isEmpty() || tfLastName.getText().trim().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Prenumele și numele sunt obligatorii.", ButtonType.OK).showAndWait();
            return;
        }
        Doctor d = (doctor != null) ? doctor : new Doctor();
        d.setFirstName(tfFirstName.getText().trim());
        d.setLastName(tfLastName.getText().trim());
        d.setSpecialization(tfSpecialization.getText().trim());
        d.setPhone(tfPhone.getText().trim());
        d.setEmail(tfEmail.getText().trim());
        if (onSave != null) onSave.accept(d);
        close();
    }

    @FXML
    public void onCancel() { close(); }

    private void close() {
        ((Stage) tfFirstName.getScene().getWindow()).close();
    }
}
