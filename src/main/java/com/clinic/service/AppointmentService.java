package com.clinic.service;

import com.clinic.dao.AppointmentDAO;
import com.clinic.model.Appointment;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class AppointmentService {

    private final AppointmentDAO dao = new AppointmentDAO();
    private final ObservableList<Appointment> appointments = FXCollections.observableArrayList();

    public void loadAll() throws SQLException {
        appointments.setAll(dao.findAll());
    }

    public ObservableList<Appointment> getAppointments() {
        return appointments;
    }

    public FilteredList<Appointment> getFilteredList() {
        return new FilteredList<>(appointments, a -> true);
    }

    public void save(Appointment a) throws SQLException {
        dao.save(a);
        appointments.add(a);
    }

    public void update(Appointment a) throws SQLException {
        dao.update(a);
        for (int i = 0; i < appointments.size(); i++) {
            if (appointments.get(i).getId() == a.getId()) {
                appointments.set(i, a);
                break;
            }
        }
    }

    public void delete(int id) throws SQLException {
        dao.delete(id);
        appointments.removeIf(a -> a.getId() == id);
    }

    public List<Appointment> findByPatient(int patientId) throws SQLException {
        return dao.findByPatient(patientId);
    }

    public List<Appointment> findByDateRange(LocalDate from, LocalDate to) throws SQLException {
        return dao.findByDateRange(from, to);
    }

    public long count() {
        return appointments.size();
    }
}
