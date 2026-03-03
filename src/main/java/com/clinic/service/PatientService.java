package com.clinic.service;

import com.clinic.dao.PatientDAO;
import com.clinic.model.Patient;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class PatientService {

    private final PatientDAO dao = new PatientDAO();
    private final ObservableList<Patient> patients = FXCollections.observableArrayList();

    public void loadAll() throws SQLException {
        patients.setAll(dao.findAll());
    }

    public ObservableList<Patient> getPatients() {
        return patients;
    }

    public FilteredList<Patient> getFilteredList() {
        return new FilteredList<>(patients, p -> true);
    }

    public SortedList<Patient> getSortedList(FilteredList<Patient> filtered) {
        return new SortedList<>(filtered);
    }

    public void save(Patient p) throws SQLException {
        dao.save(p);
        patients.add(p);
    }

    public void update(Patient p) throws SQLException {
        dao.update(p);
        for (int i = 0; i < patients.size(); i++) {
            if (patients.get(i).getId() == p.getId()) {
                patients.set(i, p);
                break;
            }
        }
    }

    public void delete(int id) throws SQLException {
        dao.delete(id);
        patients.removeIf(p -> p.getId() == id);
    }

    public List<Patient> search(String name, String cnp, String bloodType,
                                 LocalDate fromDate, LocalDate toDate) throws SQLException {
        return dao.search(name, cnp, bloodType, fromDate, toDate);
    }

    public long count() {
        return patients.size();
    }

    public Map<String, Long> groupByBloodType() {
        return patients.stream()
            .filter(p -> p.getBloodType() != null && !p.getBloodType().isBlank())
            .collect(Collectors.groupingBy(Patient::getBloodType, Collectors.counting()));
    }

    public double averageAge() {
        int currentYear = LocalDate.now().getYear();
        return patients.stream()
            .filter(p -> p.getBirthDate() != null)
            .mapToInt(p -> currentYear - p.getBirthDate().getYear())
            .average()
            .orElse(0.0);
    }
}
