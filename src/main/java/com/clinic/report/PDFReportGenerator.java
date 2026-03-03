package com.clinic.report;

import com.clinic.model.Patient;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class PDFReportGenerator {

    private static final Font TITLE_FONT = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD, BaseColor.DARK_GRAY);
    private static final Font HEADER_FONT = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.WHITE);
    private static final Font CELL_FONT = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL);
    private static final Font SMALL_FONT = new Font(Font.FontFamily.HELVETICA, 8, Font.ITALIC, BaseColor.GRAY);
    private static final BaseColor HEADER_BG = new BaseColor(52, 73, 94);
    private static final BaseColor ROW_ALT = new BaseColor(236, 240, 241);

    public static void generatePatientList(String path, List<Patient> patients,
                                            LocalDate from, LocalDate to, String bloodType) throws Exception {
        Document doc = new Document(PageSize.A4.rotate(), 30, 30, 40, 30);
        PdfWriter.getInstance(doc, new FileOutputStream(path));
        doc.open();

        addTitle(doc, "Registru Pacienți");
        addSubtitle(doc, "Perioadă: " + from + " – " + to + "  |  Grup sanguin: " + bloodType);
        addGeneratedAt(doc);

        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100);
        table.setSpacingBefore(15);
        table.setWidths(new float[]{0.5f, 1.5f, 1.5f, 1.2f, 1.5f, 1.2f, 0.8f});

        addHeaderCell(table, "ID");
        addHeaderCell(table, "Prenume");
        addHeaderCell(table, "Nume");
        addHeaderCell(table, "Data nașterii");
        addHeaderCell(table, "CNP");
        addHeaderCell(table, "Telefon");
        addHeaderCell(table, "Gr. sanguin");

        boolean alt = false;
        for (Patient p : patients) {
            BaseColor bg = alt ? ROW_ALT : BaseColor.WHITE;
            addCell(table, String.valueOf(p.getId()), bg);
            addCell(table, p.getFirstName(), bg);
            addCell(table, p.getLastName(), bg);
            addCell(table, p.getBirthDate() != null ? p.getBirthDate().toString() : "", bg);
            addCell(table, p.getCnp() != null ? p.getCnp() : "", bg);
            addCell(table, p.getPhone() != null ? p.getPhone() : "", bg);
            addCell(table, p.getBloodType() != null ? p.getBloodType() : "", bg);
            alt = !alt;
        }

        doc.add(table);

        Paragraph total = new Paragraph("Total pacienți: " + patients.size(), SMALL_FONT);
        total.setSpacingBefore(10);
        doc.add(total);

        doc.close();
    }

    public static void generateStatistics(String path, int totalPatients, int totalAppointments,
                                           double avgAppointments,
                                           List<Map<String, Object>> top5,
                                           List<Map<String, Object>> monthly,
                                           List<Map<String, Object>> bloodTypes) throws Exception {
        Document doc = new Document(PageSize.A4, 40, 40, 50, 40);
        PdfWriter.getInstance(doc, new FileOutputStream(path));
        doc.open();

        addTitle(doc, "Raport Statistic – Clinică");
        addGeneratedAt(doc);

        // Summary
        PdfPTable summary = new PdfPTable(2);
        summary.setWidthPercentage(60);
        summary.setSpacingBefore(15);
        addSummaryRow(summary, "Total pacienți", String.valueOf(totalPatients));
        addSummaryRow(summary, "Total programări", String.valueOf(totalAppointments));
        addSummaryRow(summary, "Medie programări/pacient", String.format("%.2f", avgAppointments));
        doc.add(summary);

        // Top 5 Doctors
        doc.add(new Paragraph("\nTop 5 Medici după programări", TITLE_FONT));
        PdfPTable t5 = new PdfPTable(3);
        t5.setWidthPercentage(100);
        t5.setSpacingBefore(8);
        addHeaderCell(t5, "Medic");
        addHeaderCell(t5, "Specializare");
        addHeaderCell(t5, "Total programări");
        boolean alt = false;
        for (Map<String, Object> row : top5) {
            BaseColor bg = alt ? ROW_ALT : BaseColor.WHITE;
            addCell(t5, (String) row.get("doctor"), bg);
            addCell(t5, (String) row.get("specialization"), bg);
            addCell(t5, String.valueOf(row.get("total")), bg);
            alt = !alt;
        }
        doc.add(t5);

        // Monthly
        doc.add(new Paragraph("\nProgramări pe luni", TITLE_FONT));
        PdfPTable tm = new PdfPTable(2);
        tm.setWidthPercentage(50);
        tm.setSpacingBefore(8);
        addHeaderCell(tm, "Lună");
        addHeaderCell(tm, "Total");
        alt = false;
        for (Map<String, Object> row : monthly) {
            BaseColor bg = alt ? ROW_ALT : BaseColor.WHITE;
            addCell(tm, (String) row.get("month"), bg);
            addCell(tm, String.valueOf(row.get("total")), bg);
            alt = !alt;
        }
        doc.add(tm);

        // Blood types
        doc.add(new Paragraph("\nPacienți pe grupe sanguine", TITLE_FONT));
        PdfPTable tb = new PdfPTable(2);
        tb.setWidthPercentage(40);
        tb.setSpacingBefore(8);
        addHeaderCell(tb, "Grupă sanguină");
        addHeaderCell(tb, "Total");
        alt = false;
        for (Map<String, Object> row : bloodTypes) {
            BaseColor bg = alt ? ROW_ALT : BaseColor.WHITE;
            addCell(tb, (String) row.get("bloodType"), bg);
            addCell(tb, String.valueOf(row.get("total")), bg);
            alt = !alt;
        }
        doc.add(tb);

        doc.close();
    }

    private static void addTitle(Document doc, String title) throws DocumentException {
        Paragraph p = new Paragraph(title, TITLE_FONT);
        p.setAlignment(Element.ALIGN_CENTER);
        p.setSpacingAfter(5);
        doc.add(p);
    }

    private static void addSubtitle(Document doc, String text) throws DocumentException {
        Font f = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, BaseColor.DARK_GRAY);
        Paragraph p = new Paragraph(text, f);
        p.setAlignment(Element.ALIGN_CENTER);
        doc.add(p);
    }

    private static void addGeneratedAt(Document doc) throws DocumentException {
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
        Paragraph p = new Paragraph("Generat la: " + ts, SMALL_FONT);
        p.setAlignment(Element.ALIGN_RIGHT);
        doc.add(p);
    }

    private static void addHeaderCell(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, HEADER_FONT));
        cell.setBackgroundColor(HEADER_BG);
        cell.setPadding(6);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }

    private static void addCell(PdfPTable table, String text, BaseColor bg) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "", CELL_FONT));
        cell.setBackgroundColor(bg);
        cell.setPadding(5);
        table.addCell(cell);
    }

    private static void addSummaryRow(PdfPTable table, String label, String value) {
        Font labelFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD);
        Font valFont = new Font(Font.FontFamily.HELVETICA, 10);
        table.addCell(new PdfPCell(new Phrase(label, labelFont)));
        table.addCell(new PdfPCell(new Phrase(value, valFont)));
    }
}
