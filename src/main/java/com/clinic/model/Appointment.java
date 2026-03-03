package com.clinic.model;

import javafx.beans.property.*;

import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment {

    private final IntegerProperty id = new SimpleIntegerProperty();
    private final IntegerProperty patientId = new SimpleIntegerProperty();
    private final IntegerProperty doctorId = new SimpleIntegerProperty();
    private final ObjectProperty<LocalDate> appointmentDate = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalTime> appointmentTime = new SimpleObjectProperty<>();
    private final StringProperty type = new SimpleStringProperty();
    private final StringProperty status = new SimpleStringProperty();
    private final StringProperty notes = new SimpleStringProperty();

    // Denormalized fields for display
    private final StringProperty patientName = new SimpleStringProperty();
    private final StringProperty doctorName = new SimpleStringProperty();

    public Appointment() {}

    public Appointment(int id, int patientId, int doctorId, LocalDate appointmentDate,
                       LocalTime appointmentTime, String type, String status, String notes) {
        setId(id);
        setPatientId(patientId);
        setDoctorId(doctorId);
        setAppointmentDate(appointmentDate);
        setAppointmentTime(appointmentTime);
        setType(type);
        setStatus(status);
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

    public LocalDate getAppointmentDate() { return appointmentDate.get(); }
    public ObjectProperty<LocalDate> appointmentDateProperty() { return appointmentDate; }
    public void setAppointmentDate(LocalDate appointmentDate) { this.appointmentDate.set(appointmentDate); }

    public LocalTime getAppointmentTime() { return appointmentTime.get(); }
    public ObjectProperty<LocalTime> appointmentTimeProperty() { return appointmentTime; }
    public void setAppointmentTime(LocalTime appointmentTime) { this.appointmentTime.set(appointmentTime); }

    public String getType() { return type.get(); }
    public StringProperty typeProperty() { return type; }
    public void setType(String type) { this.type.set(type); }

    public String getStatus() { return status.get(); }
    public StringProperty statusProperty() { return status; }
    public void setStatus(String status) { this.status.set(status); }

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
