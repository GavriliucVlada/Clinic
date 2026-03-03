package com.clinic.model;

import javafx.beans.property.*;

import java.time.LocalDateTime;

public class ReportHistory {

    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty reportType = new SimpleStringProperty();
    private final StringProperty parameters = new SimpleStringProperty();
    private final StringProperty filePath = new SimpleStringProperty();
    private final ObjectProperty<LocalDateTime> generatedAt = new SimpleObjectProperty<>();

    public ReportHistory() {}

    public ReportHistory(int id, String reportType, String parameters,
                         String filePath, LocalDateTime generatedAt) {
        setId(id);
        setReportType(reportType);
        setParameters(parameters);
        setFilePath(filePath);
        setGeneratedAt(generatedAt);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }
    public void setId(int id) { this.id.set(id); }

    public String getReportType() { return reportType.get(); }
    public StringProperty reportTypeProperty() { return reportType; }
    public void setReportType(String reportType) { this.reportType.set(reportType); }

    public String getParameters() { return parameters.get(); }
    public StringProperty parametersProperty() { return parameters; }
    public void setParameters(String parameters) { this.parameters.set(parameters); }

    public String getFilePath() { return filePath.get(); }
    public StringProperty filePathProperty() { return filePath; }
    public void setFilePath(String filePath) { this.filePath.set(filePath); }

    public LocalDateTime getGeneratedAt() { return generatedAt.get(); }
    public ObjectProperty<LocalDateTime> generatedAtProperty() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt.set(generatedAt); }
}
