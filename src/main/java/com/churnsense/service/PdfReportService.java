package com.churnsense.service;

import com.churnsense.model.Customer;
import com.churnsense.model.RiskLevel;
import com.churnsense.repository.CustomerRepository;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.*;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PdfReportService {

    private final CustomerRepository customerRepository;
    private final CustomerService customerService;

    public PdfReportService(CustomerRepository customerRepository, CustomerService customerService) {
        this.customerRepository = customerRepository;
        this.customerService = customerService;
    }

    public byte[] generateExecutivePdfReport() throws DocumentException, IOException {
        CustomerService.DashboardStats stats = customerService.getDashboardStats();
        List<Customer> highRiskCustomers = customerRepository.findByRiskLevel(RiskLevel.HIGH);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 36, 36, 40, 40);
        PdfWriter.getInstance(document, out);

        document.open();

        // Fonts
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new Color(37, 99, 235));
        Font subtitleFont = FontFactory.getFont(FontFactory.HELVETICA, 11, new Color(100, 116, 139));
        Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, new Color(30, 41, 59));
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
        Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 8, new Color(15, 23, 42));
        Font boldBodyFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, new Color(15, 23, 42));

        // Header Title
        Paragraph title = new Paragraph("ChurnSense Executive Risk & Retention Report", titleFont);
        title.setSpacingAfter(4);
        document.add(title);

        Paragraph subtitle = new Paragraph("A Java-Based Intelligent Customer Churn Risk Analysis and Retention Management System", subtitleFont);
        subtitle.setSpacingAfter(12);
        document.add(subtitle);

        String generatedAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm:ss"));
        Paragraph dateInfo = new Paragraph("Report Generated: " + generatedAt + "  |  Classification: Confidential Executive Dossier", FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, Color.GRAY));
        dateInfo.setSpacingAfter(16);
        document.add(dateInfo);

        // Section 1: Portfolio Overview
        Paragraph sec1 = new Paragraph("1. Executive Customer Portfolio Summary", sectionFont);
        sec1.setSpacingAfter(8);
        document.add(sec1);

        PdfPTable kpiTable = new PdfPTable(4);
        kpiTable.setWidthPercentage(100);
        kpiTable.setSpacingAfter(16);

        addKpiCell(kpiTable, "Total Customers", String.valueOf(stats.getTotalCustomers()), new Color(239, 246, 255), new Color(37, 99, 235));
        addKpiCell(kpiTable, "Historical Churn", stats.getChurnedCustomers() + " (" + stats.getChurnRatePercent() + "%)", new Color(254, 242, 242), new Color(220, 38, 38));
        addKpiCell(kpiTable, "Retained Loyalty Base", stats.getRetainedCustomers() + " (" + String.format("%.1f", 100.0 - stats.getChurnRatePercent()) + "%)", new Color(240, 253, 244), new Color(22, 163, 74));
        addKpiCell(kpiTable, "High-Risk Accounts", stats.getHighRiskCount() + " Accounts", new Color(254, 242, 242), new Color(220, 38, 38));

        document.add(kpiTable);

        // Section 2: Pure Java Rule Engine Framework
        Paragraph sec2 = new Paragraph("2. Rule Engine Scoring Architecture (Max 100 Points)", sectionFont);
        sec2.setSpacingAfter(8);
        document.add(sec2);

        PdfPTable ruleTable = new PdfPTable(3);
        ruleTable.setWidthPercentage(100);
        ruleTable.setWidths(new float[]{40, 20, 40});
        ruleTable.setSpacingAfter(16);

        addTableHeader(ruleTable, "Business Rule Description", headerFont, new Color(30, 41, 59));
        addTableHeader(ruleTable, "Risk Weight", headerFont, new Color(30, 41, 59));
        addTableHeader(ruleTable, "Evaluation Criteria", headerFont, new Color(30, 41, 59));

        addTableRow(ruleTable, "Contract Commitment Rule", "+25 Points", "Month-to-month flexibility with zero lock-in", bodyFont);
        addTableRow(ruleTable, "Support Complaints Friction Rule", "+25 Points", "> 3 logged unresolved customer service complaints", bodyFont);
        addTableRow(ruleTable, "Subscription Tenure Stability Rule", "+20 Points", "Active tenure < 6 months (high flight window)", bodyFont);
        addTableRow(ruleTable, "Monthly Spending Sensitivity Rule", "+15 Points", "Monthly charges exceeding $80.00/month", bodyFont);
        addTableRow(ruleTable, "Technical Support Coverage Rule", "+10 Points", "Broadband connection without Tech Support add-on", bodyFont);
        addTableRow(ruleTable, "Online Security Ecosystem Rule", "+5 Points", "Absence of digital security add-on package", bodyFont);

        document.add(ruleTable);

        // Section 3: High-Risk Customer Watchlist
        Paragraph sec3 = new Paragraph("3. High-Risk Customer Threat Audit (Score 61-100)", sectionFont);
        sec3.setSpacingAfter(8);
        document.add(sec3);

        PdfPTable custTable = new PdfPTable(7);
        custTable.setWidthPercentage(100);
        custTable.setWidths(new float[]{14, 18, 14, 12, 10, 12, 20});
        custTable.setSpacingAfter(20);

        Color custHeaderBg = new Color(220, 38, 38);
        addTableHeader(custTable, "Customer ID", headerFont, custHeaderBg);
        addTableHeader(custTable, "Name", headerFont, custHeaderBg);
        addTableHeader(custTable, "Contract", headerFont, custHeaderBg);
        addTableHeader(custTable, "Spend", headerFont, custHeaderBg);
        addTableHeader(custTable, "Tickets", headerFont, custHeaderBg);
        addTableHeader(custTable, "Risk Score", headerFont, custHeaderBg);
        addTableHeader(custTable, "Strategy Recommendation", headerFont, custHeaderBg);

        int count = 0;
        for (Customer c : highRiskCustomers) {
            if (count++ >= 30) break; // Limit to top 30 in PDF
            addTableRow(custTable, c.getCustomerId(), boldBodyFont, Color.WHITE);
            addTableRow(custTable, c.getCustomerName(), bodyFont, Color.WHITE);
            addTableRow(custTable, c.getContract(), bodyFont, Color.WHITE);
            addTableRow(custTable, "$" + String.format("%.2f", c.getMonthlyCharges()), bodyFont, Color.WHITE);
            addTableRow(custTable, String.valueOf(c.getComplaints()), bodyFont, Color.WHITE);
            addTableRow(custTable, c.getRiskScore() + "/100", boldBodyFont, new Color(254, 242, 242));
            addTableRow(custTable, "25% Renewal Discount + Concierge", bodyFont, Color.WHITE);
        }

        if (highRiskCustomers.isEmpty()) {
            PdfPCell emptyCell = new PdfPCell(new Phrase("No high-risk customer accounts detected.", bodyFont));
            emptyCell.setColspan(7);
            emptyCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            emptyCell.setPadding(8);
            custTable.addCell(emptyCell);
        }

        document.add(custTable);

        // Footer note
        Paragraph footer = new Paragraph("ChurnSense v2.0 - Pure Java Capstone Architecture. Certified Spring Data JPA & OOP Engine.", FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, Color.GRAY));
        footer.setAlignment(Element.ALIGN_RIGHT);
        document.add(footer);

        document.close();
        return out.toByteArray();
    }

    private void addKpiCell(PdfPTable table, String label, String value, Color bgColor, Color textColor) {
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(bgColor);
        cell.setPadding(10);
        cell.setBorderColor(new Color(226, 232, 240));

        Paragraph lbl = new Paragraph(label, FontFactory.getFont(FontFactory.HELVETICA, 8, new Color(100, 116, 139)));
        Paragraph val = new Paragraph(value, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, textColor));

        cell.addElement(lbl);
        cell.addElement(val);
        table.addCell(cell);
    }

    private void addTableHeader(PdfPTable table, String text, Font font, Color bgColor) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(bgColor);
        cell.setPadding(6);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }

    private void addTableRow(PdfPTable table, String col1, String col2, String col3, Font font) {
        addTableRow(table, col1, font, Color.WHITE);
        addTableRow(table, col2, font, Color.WHITE);
        addTableRow(table, col3, font, Color.WHITE);
    }

    private void addTableRow(PdfPTable table, String text, Font font, Color bgColor) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "-", font));
        cell.setPadding(5);
        cell.setBackgroundColor(bgColor);
        cell.setBorderColor(new Color(226, 232, 240));
        table.addCell(cell);
    }
}
