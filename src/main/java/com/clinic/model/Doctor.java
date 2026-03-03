package com.clinic.model;

import javafx.beans.property.*;

public class Doctor {

    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty firstName = new SimpleStringProperty();
    private final StringProperty lastName = new SimpleStringProperty();
    private final StringProperty specialization = new SimpleStringProperty();
    private final StringProperty phone = new SimpleStringProperty();
    private final StringProperty email = new SimpleStringProperty();

    public Doctor() {}

    public Doctor(int id, String firstName, String lastName, String specialization,
                  String phone, String email) {
        setId(id);
        setFirstName(firstName);
        setLastName(lastName);
        setSpecialization(specialization);
        setPhone(phone);
        setEmail(email);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }
    public void setId(int id) { this.id.set(id); }

    public String getFirstName() { return firstName.get(); }
    public StringProperty firstNameProperty() { return firstName; }
    public void setFirstName(String firstName) { this.firstName.set(firstName); }

    public String getLastName() { return lastName.get(); }
    public StringProperty lastNameProperty() { return lastName; }
    public void setLastName(String lastName) { this.lastName.set(lastName); }

    public String getSpecialization() { return specialization.get(); }
    public StringProperty specializationProperty() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization.set(specialization); }

    public String getPhone() { return phone.get(); }
    public StringProperty phoneProperty() { return phone; }
    public void setPhone(String phone) { this.phone.set(phone); }

    public String getEmail() { return email.get(); }
    public StringProperty emailProperty() { return email; }
    public void setEmail(String email) { this.email.set(email); }

    public String getFullName() {
        return "Dr. " + (firstName.get() != null ? firstName.get() : "") + " " +
               (lastName.get() != null ? lastName.get() : "");
    }

    @Override
    public String toString() {
        return getFullName();
    }
}
