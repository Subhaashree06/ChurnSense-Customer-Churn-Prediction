package com.churnsense.controller;

import com.churnsense.model.Customer;
import com.churnsense.model.RiskLevel;
import com.churnsense.service.CustomerService;
import com.churnsense.service.DataImportExportService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final DataImportExportService dataImportExportService;

    public CustomerController(CustomerService customerService,
                              DataImportExportService dataImportExportService) {
        this.customerService = customerService;
        this.dataImportExportService = dataImportExportService;
    }

    @GetMapping
    public String listCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) RiskLevel riskLevel,
            @RequestParam(required = false) String contract,
            @RequestParam(required = false) String churn,
            Model model) {

        Page<Customer> customerPage = customerService.getCustomersPaged(page, size, query, riskLevel, contract, churn);

        model.addAttribute("customerPage", customerPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", customerPage.getTotalPages());
        model.addAttribute("totalElements", customerPage.getTotalElements());
        model.addAttribute("query", query);
        model.addAttribute("riskLevel", riskLevel);
        model.addAttribute("contract", contract);
        model.addAttribute("churn", churn);
        model.addAttribute("activeNav", "customers");

        return "customers";
    }

    @GetMapping("/new")
    public String newCustomerForm(Model model) {
        Customer customer = new Customer();
        customer.setContract("Month-to-month");
        customer.setInternetService("Fiber optic");
        customer.setPaymentMethod("Electronic check");
        customer.setPhoneService("Yes");
        customer.setPaperlessBilling("Yes");
        customer.setTenure(12);
        customer.setMonthlyCharges(65.0);
        customer.setComplaints(0);
        customer.setChurn("No");

        model.addAttribute("customer", customer);
        model.addAttribute("isEdit", false);
        model.addAttribute("activeNav", "customers");
        return "customer-form";
    }

    @GetMapping("/edit/{id}")
    public String editCustomerForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return customerService.getCustomerById(id)
                .map(c -> {
                    model.addAttribute("customer", c);
                    model.addAttribute("isEdit", true);
                    model.addAttribute("activeNav", "customers");
                    return "customer-form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Customer not found.");
                    return "redirect:/customers";
                });
    }

    @PostMapping("/save")
    public String saveCustomer(@ModelAttribute Customer customer, RedirectAttributes redirectAttributes) {
        try {
            Customer saved = customerService.saveCustomer(customer);
            redirectAttributes.addFlashAttribute("successMessage", 
                    "Customer " + saved.getCustomerName() + " (" + saved.getCustomerId() + ") saved and risk score calculated successfully!");
            return "redirect:/customers/" + saved.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error saving customer: " + e.getMessage());
            return "redirect:/customers";
        }
    }

    @GetMapping("/{id}")
    public String customerDetails(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return customerService.getCustomerById(id)
                .map(c -> {
                    model.addAttribute("customer", c);
                    model.addAttribute("activeNav", "customers");
                    return "customer-detail";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Customer not found.");
                    return "redirect:/customers";
                });
    }

    @PostMapping("/{id}/assess")
    public String assessCustomerRisk(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Customer updated = customerService.assessCustomer(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Customer risk score re-evaluated: " + updated.getRiskScore() + "/100 (" + updated.getRiskLevel().getDisplayName() + ")");
            return "redirect:/customers/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Evaluation error: " + e.getMessage());
            return "redirect:/customers/" + id;
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteCustomer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            customerService.deleteCustomer(id);
            redirectAttributes.addFlashAttribute("successMessage", "Customer successfully deleted.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete customer: " + e.getMessage());
        }
        return "redirect:/customers";
    }

    @PostMapping("/upload")
    public String uploadCsv(@RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select a valid CSV file to upload.");
            return "redirect:/customers";
        }
        try {
            DataImportExportService.ImportResult result = dataImportExportService.importCustomersFromCsv(file.getInputStream());
            redirectAttributes.addFlashAttribute("successMessage",
                    String.format("CSV Ingested: %d records added, %d updated, %d skipped.",
                            result.getImportedCount(), result.getUpdatedCount(), result.getFailedCount()));
            if (!result.getErrorMessages().isEmpty()) {
                redirectAttributes.addFlashAttribute("warningMessage",
                        "Sample notices: " + String.join(" | ", result.getErrorMessages()));
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "CSV Upload Error: " + e.getMessage());
        }
        return "redirect:/customers";
    }

    @PostMapping("/seed")
    public String seedSampleData(@RequestParam(defaultValue = "200") int count, RedirectAttributes redirectAttributes) {
        try {
            int seeded = dataImportExportService.seedSampleTelcoData(count);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Successfully seeded " + seeded + " customer records and scored them with the Java Rule Engine!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to seed sample data: " + e.getMessage());
        }
        return "redirect:/customers";
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportCsv() {
        try {
            byte[] csvBytes = dataImportExportService.exportCustomersToCsv();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"ChurnSense_Customers_Export.csv\"")
                    .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                    .body(csvBytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
