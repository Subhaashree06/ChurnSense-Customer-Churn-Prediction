package com.churnsense.controller;

import com.churnsense.model.Customer;
import com.churnsense.model.RiskLevel;
import com.churnsense.repository.CustomerRepository;
import com.churnsense.service.BehaviourAnalysisService;
import com.churnsense.service.CustomerService;
import com.churnsense.service.DataImportExportService;
import com.churnsense.service.PdfReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private final CustomerService customerService;
    private final CustomerRepository customerRepository;
    private final BehaviourAnalysisService behaviourAnalysisService;
    private final DataImportExportService dataImportExportService;
    private final PdfReportService pdfReportService;

    public ReportController(CustomerService customerService,
                            CustomerRepository customerRepository,
                            BehaviourAnalysisService behaviourAnalysisService,
                            DataImportExportService dataImportExportService,
                            PdfReportService pdfReportService) {
        this.customerService = customerService;
        this.customerRepository = customerRepository;
        this.behaviourAnalysisService = behaviourAnalysisService;
        this.dataImportExportService = dataImportExportService;
        this.pdfReportService = pdfReportService;
    }

    @GetMapping
    public String showReportsPage(Model model) {
        CustomerService.DashboardStats stats = customerService.getDashboardStats();
        BehaviourAnalysisService.SpendingAnalysis spending = behaviourAnalysisService.getSpendingAnalysis();
        BehaviourAnalysisService.SubscriptionAndComplaintsAnalysis subComp = behaviourAnalysisService.getSubscriptionAndComplaintsAnalysis();
        BehaviourAnalysisService.BehaviourTrends trends = behaviourAnalysisService.getBehaviourTrends();

        model.addAttribute("stats", stats);
        model.addAttribute("spending", spending);
        model.addAttribute("subComp", subComp);
        model.addAttribute("trends", trends);
        model.addAttribute("reportDate", LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")));
        model.addAttribute("activeNav", "reports");

        return "reports";
    }

    @GetMapping("/download/csv")
    public ResponseEntity<byte[]> downloadCsvReport() {
        try {
            byte[] csvBytes = dataImportExportService.exportCustomersToCsv();
            String filename = "ChurnSense_Risk_Analysis_" + 
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv";
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                    .body(csvBytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/download/pdf")
    public ResponseEntity<byte[]> downloadPdfReport() {
        try {
            byte[] pdfBytes = pdfReportService.generateExecutivePdfReport();
            String filename = "ChurnSense_Executive_Report_" +
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".pdf";
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/print")
    public String printableExecutiveReport(Model model) {
        CustomerService.DashboardStats stats = customerService.getDashboardStats();
        BehaviourAnalysisService.SpendingAnalysis spending = behaviourAnalysisService.getSpendingAnalysis();
        BehaviourAnalysisService.SubscriptionAndComplaintsAnalysis subComp = behaviourAnalysisService.getSubscriptionAndComplaintsAnalysis();
        BehaviourAnalysisService.BehaviourTrends trends = behaviourAnalysisService.getBehaviourTrends();
        List<Customer> topHighRisk = customerRepository.findByRiskLevel(RiskLevel.HIGH);

        model.addAttribute("stats", stats);
        model.addAttribute("spending", spending);
        model.addAttribute("subComp", subComp);
        model.addAttribute("trends", trends);
        model.addAttribute("highRiskCustomers", topHighRisk);
        model.addAttribute("reportGeneratedAt", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        return "print-report";
    }
}
