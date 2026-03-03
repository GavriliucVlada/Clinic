package com.clinic.model;

import javafx.beans.property.*;

import java.time.LocalDate;

public class MedicalRecord {

    private final IntegerProperty id = new SimpleIntegerProperty();
    private final IntegerProperty patientId = new SimpleIntegerProperty();
    private final IntegerProperty doctorId = new SimpleIntegerProperty();
    private final ObjectProperty<LocalDate> recordDate = new SimpleObjectProperty<>();
    private final StringProperty diagnosis = new SimpleStringProperty();
    private final StringProperty treatment = new SimpleStringProperty();
    private final StringProperty notes = new SimpleStringProperty();

    // Denormalized fields for display
    private final StringProperty patientName = new SimpleStringProperty();
    private final StringProperty doctorName = new SimpleStringProperty();

    public MedicalRecord() {}

    public MedicalRecord(int id, int patientId, int doctorId, LocalDate recordDate,
                         String diagnosis, String treatment, String notes) {
        setId(id);
        setPatientId(patientId);
        setDoctorId(doctorId);
        setRecordDate(recordDate);
        setDiagnosis(diagnosis);
        setTreatment(treatment);
        setNotes(notes);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }
    public void setId(int id) { this.id.set(id); }

    public int getPatientId() { return patientId.get(); }
    public IntegerProperty patientIdProperty() { return patientId; }
    public void setPatientId(int patientId) { this.patientId.set(patientId); }

    public int getDoctorId() { return doctorId.get(); }
    public IntegerProperty doctorIdProperty() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId.set(doctorId); }

    public LocalDate getRecordDate() { return recordDate.get(); }
    public ObjectProperty<LocalDate> recordDateProperty() { return recordDate; }
    public void setRecordDate(LocalDate recordDate) { this.recordDate.set(recordDate); }

    public String getDiagnosis() { return diagnosis.get(); }
    public StringProperty diagnosisProperty() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis.set(diagnosis); }

    public String getTreatment() { return treatment.get(); }
    public StringProperty treatmentProperty() { return treatment; }
    public void setTreatment(String treatment) { this.treatment.set(treatment); }

    public String getNotes() { return notes.get(); }
    public StringProperty notesProperty() { return notes; }
    public void setNotes(String notes) { this.notes.set(notes); }

    public String getPatientName() { return patientName.get(); }
    public StringProperty patientNameProperty() { return patientName; }
    public void setPatientName(String patientName) { this.patientName.set(patientName); }

    public String getDoctorName() { return doctorName.get(); }
    public StringProperty doctorNameProperty() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName.set(doctorName); }
}
