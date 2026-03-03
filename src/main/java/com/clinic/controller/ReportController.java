package com.clinic.controller;

import com.clinic.dao.PatientDAO;
import com.clinic.dao.ReportHistoryDAO;
import com.clinic.model.Patient;
import com.clinic.model.ReportHistory;
import com.clinic.report.PDFReportGenerator;
import com.clinic.report.XLSXReportGenerator;
import com.clinic.service.StatisticsService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class ReportController {

    @FXML private ComboBox<String> cbReportType;
    @FXML private ComboBox<String> cbFormat;
    @FXML private DatePicker dpFrom;
    @FXML private DatePicker dpTo;
    @FXML private ComboBox<String> cbBloodType;
    @FXML private Label statusLabel;

    @FXML private TableView<ReportHistory> historyTable;
    @FXML private TableColumn<ReportHistory, String> colHistType;
    @FXML private TableColumn<ReportHistory, String> colHistParams;
    @FXML private TableColumn<ReportHistory, LocalDateTime> colHistDate;
    @FXML private TableColumn<ReportHistory, String> colHistPath;

    private final PatientDAO patientDAO = new PatientDAO();
    private final ReportHistoryDAO historyDAO = new ReportHistoryDAO();
    private final StatisticsService statsService = new StatisticsService();

    @FXML
    public void initialize() {
        cbReportType.getItems().addAll("Listă Pacienți", "Raport Statistic");
        cbReportType.setValue("Listă Pacienți");
        cbFormat.getItems().addAll("PDF", "XLSX");
        cbFormat.setValue("PDF");
        cbBloodType.getItems().addAll("Toate", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");
        cbBloodType.setValue("Toate");
        dpFrom.setValue(LocalDate.now().withDayOfMonth(1));
        dpTo.setValue(LocalDate.now());

        historyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        colHistType.setCellValueFactory(new PropertyValueFactory<>("reportType"));
        colHistParams.setCellValueFactory(new PropertyValueFactory<>("parameters"));
        colHistDate.setCellValueFactory(new PropertyValueFactory<>("generatedAt"));
        colHistPath.setCellValueFactory(new PropertyValueFactory<>("filePath"));

        loadHistory();
    }

    @FXML
    public void onGenerate() {
        try {
            String type = cbReportType.getValue();
            String format = cbFormat.getValue();
            LocalDate from = dpFrom.getValue();
            LocalDate to = dpTo.getValue();
            String bt = cbBloodType.getValue();

            File reportsDir = new File(System.getProperty("user.dir") + "/reports");
            if (!reportsDir.exists()) reportsDir.mkdirs();

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = (type.contains("Statistic") ? "statistic" : "pacienti") + "_" + timestamp;

            String filePath;
            String params = "Tip: " + type + ", De la: " + from + ", Până la: " + to + ", Grup sanguin: " + bt;

            if ("PDF".equals(format)) {
                filePath = reportsDir.getAbsolutePath() + "/" + fileName + ".pdf";
                if (type.contains("Statistic")) {
                    generateStatsPDF(filePath, from, to);
                } else {
                    generatePatientsPDF(filePath, from, to, bt);
                }
            } else {
                filePath = reportsDir.getAbsolutePath() + "/" + fileName + ".xlsx";
                if (type.contains("Statistic")) {
                    generateStatsXLSX(filePath, from, to);
                } else {
                    generatePatientsXLSX(filePath, from, to, bt);
                }
            }

            ReportHistory rh = new ReportHistory();
            rh.setReportType(type);
            rh.setParameters(params);
            rh.setFilePath(filePath);
            historyDAO.save(rh);

            statusLabel.setText("Raport generat: " + filePath);
            loadHistory();

            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Raport generat");
            info.setHeaderText("Raportul a fost salvat cu succes.");
            info.setContentText(filePath);
            info.showAndWait();

        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Eroare la generarea raportului: " + e.getMessage(), ButtonType.OK).showAndWait();
            e.printStackTrace();
        }
    }

    private void generatePatientsPDF(String path, LocalDate from, LocalDate to, String bt) throws Exception {
        List<Patient> patients = patientDAO.search(null, null,
            (bt != null && !bt.equals("Toate")) ? bt : null, from, to);
        PDFReportGenerator.generatePatientList(path, patients, from, to, bt);
    }

    private void generatePatientsPDF(String path, LocalDate from, LocalDate to) throws Exception {
        generatePatientsPDF(path, from, to, "Toate");
    }

    private void generateStatsPDF(String path, LocalDate from, LocalDate to) throws Exception {
        List<Map<String, Object>> top5 = statsService.getTop5DoctorsByAppointments();
        List<Map<String, Object>> monthly = statsService.getAppointmentsPerMonth();
        List<Map<String, Object>> bloodTypes = statsService.getPatientsByBloodType();
        int totalPatients = statsService.getTotalPatients();
        int totalAppointments = statsService.getTotalAppointments();
        double avg = statsService.getAvgAppointmentsPerPatient();
        PDFReportGenerator.generateStatistics(path, totalPatients, totalAppointments, avg, top5, monthly, bloodTypes);
    }

    private void generatePatientsXLSX(String path, LocalDate from, LocalDate to, String bt) throws Exception {
        List<Patient> patients = patientDAO.search(null, null,
            (bt != null && !bt.equals("Toate")) ? bt : null, from, to);
        XLSXReportGenerator.generatePatientList(path, patients, from, to, bt);
    }

    private void generateStatsXLSX(String path, LocalDate from, LocalDate to) throws Exception {
        List<Map<String, Object>> top5 = statsService.getTop5DoctorsByAppointments();
        List<Map<String, Object>> monthly = statsService.getAppointmentsPerMonth();
        List<Map<String, Object>> bloodTypes = statsService.getPatientsByBloodType();
        int totalPatients = statsService.getTotalPatients();
        int totalAppointments = statsService.getTotalAppointments();
        double avg = statsService.getAvgAppointmentsPerPatient();
        XLSXReportGenerator.generateStatistics(path, totalPatients, totalAppointments, avg, top5, monthly, bloodTypes);
    }

    private void loadHistory() {
        try {
            historyTable.setItems(FXCollections.observableArrayList(historyDAO.findAll()));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
