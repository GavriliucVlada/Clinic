package com.clinic.controller;

import com.clinic.dao.DoctorDAO;
import com.clinic.dao.PatientDAO;
import com.clinic.model.Doctor;
import com.clinic.model.MedicalRecord;
import com.clinic.model.Patient;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.function.Consumer;

public class MedicalRecordDialogController {

    @FXML private ComboBox<Patient> cbPatient;
    @FXML private ComboBox<Doctor> cbDoctor;
    @FXML private DatePicker dpDate;
    @FXML private TextArea taDiagnosis;
    @FXML private TextArea taTreatment;
    @FXML private TextArea taNotes;

    private MedicalRecord record;
    private Consumer<MedicalRecord> onSave;

    @FXML
    public void initialize() {
        try {
            cbPatient.getItems().setAll(new PatientDAO().findAll());
            cbDoctor.getItems().setAll(new DoctorDAO().findAll());
        } catch (SQLException e) {
            e.printStackTrace();
        }
        dpDate.setValue(java.time.LocalDate.now());
    }

    public void setRecord(MedicalRecord r) {
        this.record = r;
        if (r != null) {
            cbPatient.getItems().stream().filter(p -> p.getId() == r.getPatientId()).findFirst().ifPresent(cbPatient::setValue);
            cbDoctor.getItems().stream().filter(d -> d.getId() == r.getDoctorId()).findFirst().ifPresent(cbDoctor::setValue);
            dpDate.setValue(r.getRecordDate());
            taDiagnosis.setText(r.getDiagnosis());
            taTreatment.setText(r.getTreatment());
            taNotes.setText(r.getNotes());
        }
    }

    public void setOnSave(Consumer<MedicalRecord> onSave) { this.onSave = onSave; }

    @FXML
    public void onSave() {
        if (cbPatient.getValue() == null || cbDoctor.getValue() == null || dpDate.getValue() == null) {
            new Alert(Alert.AlertType.WARNING, "Pacientul, medicul și data sunt obligatorii.", ButtonType.OK).showAndWait();
            return;
        }
        MedicalRecord r = (record != null) ? record : new MedicalRecord();
        r.setPatientId(cbPatient.getValue().getId());
        r.setDoctorId(cbDoctor.getValue().getId());
        r.setPatientName(cbPatient.getValue().getFullName());
        r.setDoctorName(cbDoctor.getValue().getFullName());
        r.setRecordDate(dpDate.getValue());
        r.setDiagnosis(taDiagnosis.getText().trim());
        r.setTreatment(taTreatment.getText().trim());
        r.setNotes(taNotes.getText().trim());
        if (onSave != null) onSave.accept(r);
        close();
    }

    @FXML
    public void onCancel() { close(); }

    private void close() { ((Stage) cbPatient.getScene().getWindow()).close(); }
}
