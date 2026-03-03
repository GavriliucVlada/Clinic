package com.clinic.model;

import javafx.beans.property.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Patient {

    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty firstName = new SimpleStringProperty();
    private final StringProperty lastName = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> birthDate = new SimpleObjectProperty<>();
    private final StringProperty cnp = new SimpleStringProperty();
    private final StringProperty phone = new SimpleStringProperty();
    private final StringProperty email = new SimpleStringProperty();
    private final StringProperty address = new SimpleStringProperty();
    private final StringProperty bloodType = new SimpleStringProperty();
    private final ObjectProperty<LocalDateTime> createdAt = new SimpleObjectProperty<>();

    public Patient() {}

    public Patient(int id, String firstName, String lastName, LocalDate birthDate,
                   String cnp, String phone, String email, String address,
                   String bloodType, LocalDateTime createdAt) {
        setId(id);
        setFirstName(firstName);
        setLastName(lastName);
        setBirthDate(birthDate);
        setCnp(cnp);
        setPhone(phone);
        setEmail(email);
        setAddress(address);
        setBloodType(bloodType);
        setCreatedAt(createdAt);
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

    public LocalDate getBirthDate() { return birthDate.get(); }
    public ObjectProperty<LocalDate> birthDateProperty() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate.set(birthDate); }

    public String getCnp() { return cnp.get(); }
    public StringProperty cnpProperty() { return cnp; }
    public void setCnp(String cnp) { this.cnp.set(cnp); }

    public String getPhone() { return phone.get(); }
    public StringProperty phoneProperty() { return phone; }
    public void setPhone(String phone) { this.phone.set(phone); }

    public String getEmail() { return email.get(); }
    public StringProperty emailProperty() { return email; }
    public void setEmail(String email) { this.email.set(email); }

    public String getAddress() { return address.get(); }
    public StringProperty addressProperty() { return address; }
    public void setAddress(String address) { this.address.set(address); }

    public String getBloodType() { return bloodType.get(); }
    public StringProperty bloodTypeProperty() { return bloodType; }
    public void setBloodType(String bloodType) { this.bloodType.set(bloodType); }

    public LocalDateTime getCreatedAt() { return createdAt.get(); }
    public ObjectProperty<LocalDateTime> createdAtProperty() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt.set(createdAt); }

    public String getFullName() {
        return (firstName.get() != null ? firstName.get() : "") + " " +
               (lastName.get() != null ? lastName.get() : "");
    }

    @Override
    public String toString() {
        return getFullName();
    }
}
