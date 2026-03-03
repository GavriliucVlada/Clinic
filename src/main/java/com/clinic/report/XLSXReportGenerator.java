package com.clinic.report;

import com.clinic.model.Patient;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;

import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class XLSXReportGenerator {

    public static void generatePatientList(String path, List<Patient> patients,
                                            LocalDate from, LocalDate to, String bloodType) throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFSheet sheet = wb.createSheet("Pacienți");

            CellStyle titleStyle = createTitleStyle(wb);
            CellStyle headerStyle = createHeaderStyle(wb);
            CellStyle dataStyle = createDataStyle(wb, false);
            CellStyle dataStyleAlt = createDataStyle(wb, true);

            // Title row
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("Registru Pacienți – " + from + " la " + to);
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 6));

            // Generated at
            Row genRow = sheet.createRow(1);
            genRow.createCell(0).setCellValue("Generat: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));

            // Headers
            String[] headers = {"ID", "Prenume", "Nume", "Data nașterii", "CNP", "Telefon", "Grupă sanguină"};
            Row headerRow = sheet.createRow(3);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Data
            int rowNum = 4;
            for (Patient p : patients) {
                Row row = sheet.createRow(rowNum++);
                CellStyle style = (rowNum % 2 == 0) ? dataStyleAlt : dataStyle;
                row.createCell(0).setCellValue(p.getId());
                row.createCell(1).setCellValue(p.getFirstName() != null ? p.getFirstName() : "");
                row.createCell(2).setCellValue(p.getLastName() != null ? p.getLastName() : "");
                row.createCell(3).setCellValue(p.getBirthDate() != null ? p.getBirthDate().toString() : "");
                row.createCell(4).setCellValue(p.getCnp() != null ? p.getCnp() : "");
                row.createCell(5).setCellValue(p.getPhone() != null ? p.getPhone() : "");
                row.createCell(6).setCellValue(p.getBloodType() != null ? p.getBloodType() : "");
                for (int i = 0; i < 7; i++) row.getCell(i).setCellStyle(style);
            }

            // Total row
            Row totalRow = sheet.createRow(rowNum + 1);
            totalRow.createCell(0).setCellValue("Total: " + patients.size() + " pacienți");

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);

            try (FileOutputStream fos = new FileOutputStream(path)) {
                wb.write(fos);
            }
        }
    }

    public static void generateStatistics(String path, int totalPatients, int totalAppointments,
                                           double avgAppointments,
                                           List<Map<String, Object>> top5,
                                           List<Map<String, Object>> monthly,
                                           List<Map<String, Object>> bloodTypes) throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            CellStyle titleStyle = createTitleStyle(wb);
            CellStyle headerStyle = createHeaderStyle(wb);
            CellStyle dataStyle = createDataStyle(wb, false);
            CellStyle dataStyleAlt = createDataStyle(wb, true);

            // Sheet 1: Summary
            XSSFSheet summary = wb.createSheet("Sumar");
            Row t = summary.createRow(0);
            t.createCell(0).setCellValue("Raport Statistic Clinică");
            t.getCell(0).setCellStyle(titleStyle);
            summary.addMergedRegion(new CellRangeAddress(0, 0, 0, 2));
            summary.createRow(1).createCell(0).setCellValue("Generat: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
            writeKV(summary, 3, "Total pacienți", String.valueOf(totalPatients), headerStyle, dataStyle);
            writeKV(summary, 4, "Total programări", String.valueOf(totalAppointments), headerStyle, dataStyle);
            writeKV(summary, 5, "Medie programări/pacient", String.format("%.2f", avgAppointments), headerStyle, dataStyle);
            summary.autoSizeColumn(0); summary.autoSizeColumn(1);

            // Sheet 2: Top 5
            XSSFSheet shTop5 = wb.createSheet("Top 5 Medici");
            writeSheetTitle(shTop5, "Top 5 Medici după programări", titleStyle, 3);
            String[] h5 = {"Medic", "Specializare", "Total programări"};
            writeHeaders(shTop5, 2, h5, headerStyle);
            int r = 3;
            for (Map<String, Object> row : top5) {
                Row dataRow = shTop5.createRow(r++);
                dataRow.createCell(0).setCellValue((String) row.get("doctor"));
                dataRow.createCell(1).setCellValue((String) row.get("specialization"));
                dataRow.createCell(2).setCellValue((Integer) row.get("total"));
                CellStyle style = (r % 2 == 0) ? dataStyleAlt : dataStyle;
                for (int i = 0; i < 3; i++) dataRow.getCell(i).setCellStyle(style);
            }
            for (int i = 0; i < 3; i++) shTop5.autoSizeColumn(i);

            // Sheet 3: Monthly
            XSSFSheet shMonth = wb.createSheet("Lunar");
            writeSheetTitle(shMonth, "Programări pe luni", titleStyle, 2);
            writeHeaders(shMonth, 2, new String[]{"Lună", "Total"}, headerStyle);
            r = 3;
            for (Map<String, Object> row : monthly) {
                Row dataRow = shMonth.createRow(r++);
                dataRow.createCell(0).setCellValue((String) row.get("month"));
                dataRow.createCell(1).setCellValue((Integer) row.get("total"));
                CellStyle style = (r % 2 == 0) ? dataStyleAlt : dataStyle;
                for (int i = 0; i < 2; i++) dataRow.getCell(i).setCellStyle(style);
            }
            shMonth.autoSizeColumn(0); shMonth.autoSizeColumn(1);

            // Sheet 4: Blood types
            XSSFSheet shBlood = wb.createSheet("Grupe Sanguine");
            writeSheetTitle(shBlood, "Pacienți pe grupe sanguine", titleStyle, 2);
            writeHeaders(shBlood, 2, new String[]{"Grupă sanguină", "Total"}, headerStyle);
            r = 3;
            for (Map<String, Object> row : bloodTypes) {
                Row dataRow = shBlood.createRow(r++);
                dataRow.createCell(0).setCellValue((String) row.get("bloodType"));
                dataRow.createCell(1).setCellValue((Integer) row.get("total"));
                CellStyle style = (r % 2 == 0) ? dataStyleAlt : dataStyle;
                for (int i = 0; i < 2; i++) dataRow.getCell(i).setCellStyle(style);
            }
            shBlood.autoSizeColumn(0); shBlood.autoSizeColumn(1);

            try (FileOutputStream fos = new FileOutputStream(path)) {
                wb.write(fos);
            }
        }
    }

    private static void writeKV(Sheet sheet, int rowNum, String key, String value,
                                  CellStyle keyStyle, CellStyle valStyle) {
        Row row = sheet.createRow(rowNum);
        Cell k = row.createCell(0);
        k.setCellValue(key);
        k.setCellStyle(keyStyle);
        Cell v = row.createCell(1);
        v.setCellValue(value);
        v.setCellStyle(valStyle);
    }

    private static void writeSheetTitle(Sheet sheet, String title, CellStyle style, int cols) {
        Row row = sheet.createRow(0);
        Cell cell = row.createCell(0);
        cell.setCellValue(title);
        cell.setCellStyle(style);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, cols - 1));
    }

    private static void writeHeaders(Sheet sheet, int rowNum, String[] headers, CellStyle style) {
        Row row = sheet.createRow(rowNum);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = row.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(style);
        }
    }

    private static CellStyle createTitleStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 14);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font whiteFont = wb.createFont();
        whiteFont.setBold(true);
        whiteFont.setFontHeightInPoints((short) 14);
        whiteFont.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(whiteFont);
        return style;
    }

    private static CellStyle createHeaderStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_TEAL.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private static CellStyle createDataStyle(Workbook wb, boolean alternate) {
        CellStyle style = wb.createCellStyle();
        if (alternate) {
            style.setFillForegroundColor(IndexedColors.LIGHT_TURQUOISE.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        }
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }
}
