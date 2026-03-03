package com.clinic.controller;

import com.clinic.dao.DoctorDAO;
import com.clinic.dao.PatientDAO;
import com.clinic.model.Appointment;
import com.clinic.model.Doctor;
import com.clinic.model.Patient;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalTime;
import java.util.function.Consumer;

public class AppointmentDialogController {

    @FXML private ComboBox<Patient> cbPatient;
    @FXML private ComboBox<Doctor> cbDoctor;
    @FXML private DatePicker dpDate;
    @FXML private TextField tfTime;
    @FXML private ComboBox<String> cbType;
    @FXML private ComboBox<String> cbStatus;
    @FXML private TextArea taNotes;

    private Appointment appointment;
    private Consumer<Appointment> onSave;

    @FXML
    public void initialize() {
        cbType.getItems().addAll("Consultație", "Control", "Urgență", "Procedură");
        cbStatus.getItems().addAll("Programat", "Confirmat", "Anulat", "Finalizat");
        cbStatus.setValue("Programat");

        try {
            cbPatient.getItems().setAll(new PatientDAO().findAll());
            cbDoctor.getItems().setAll(new DoctorDAO().findAll());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void setAppointment(Appointment a) {
        this.appointment = a;
        if (a != null) {
            cbPatient.getItems().stream()
                .filter(p -> p.getId() == a.getPatientId()).findFirst()
                .ifPresent(cbPatient::setValue);
            cbDoctor.getItems().stream()
                .filter(d -> d.getId() == a.getDoctorId()).findFirst()
                .ifPresent(cbDoctor::setValue);
            dpDate.setValue(a.getAppointmentDate());
            tfTime.setText(a.getAppointmentTime() != null ? a.getAppointmentTime().toString() : "");
            cbType.setValue(a.getType());
            cbStatus.setValue(a.getStatus());
            taNotes.setText(a.getNotes());
        }
    }

    public void setOnSave(Consumer<Appointment> onSave) { this.onSave = onSave; }

    @FXML
    public void onSave() {
        if (cbPatient.getValue() == null || cbDoctor.getValue() == null || dpDate.getValue() == null) {
            new Alert(Alert.AlertType.WARNING, "Pacientul, medicul și data sunt obligatorii.", ButtonType.OK).showAndWait();
            return;
        }
        Appointment a = (appointment != null) ? appointment : new Appointment();
        a.setPatientId(cbPatient.getValue().getId());
        a.setDoctorId(cbDoctor.getValue().getId());
        a.setPatientName(cbPatient.getValue().getFullName());
        a.setDoctorName(cbDoctor.getValue().getFullName());
        a.setAppointmentDate(dpDate.getValue());
        String timeStr = tfTime.getText().trim();
        if (!timeStr.isEmpty()) {
            try {
                if (timeStr.matches("\\d{1,2}:\\d{2}")) a.setAppointmentTime(LocalTime.parse(timeStr));
            } catch (Exception ignored) {}
        }
        a.setType(cbType.getValue());
        a.setStatus(cbStatus.getValue());
        a.setNotes(taNotes.getText());
        if (onSave != null) onSave.accept(a);
        close();
    }

    @FXML
    public void onCancel() { close(); }

    private void close() { ((Stage) cbPatient.getScene().getWindow()).close(); }
}
