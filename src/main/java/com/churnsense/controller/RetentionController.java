package com.churnsense.controller;

import com.churnsense.model.Customer;
import com.churnsense.model.RetentionAction;
import com.churnsense.model.RiskLevel;
import com.churnsense.repository.CustomerRepository;
import com.churnsense.repository.RetentionActionRepository;
import com.churnsense.service.CustomerService;
import com.churnsense.service.ExplainabilityAndRetentionService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/retention")
public class RetentionController {

    private final CustomerRepository customerRepository;
    private final RetentionActionRepository retentionActionRepository;
    private final CustomerService customerService;
    private final ExplainabilityAndRetentionService explainabilityService;

    public RetentionController(CustomerRepository customerRepository,
                               RetentionActionRepository retentionActionRepository,
                               CustomerService customerService,
                               ExplainabilityAndRetentionService explainabilityService) {
        this.customerRepository = customerRepository;
        this.retentionActionRepository = retentionActionRepository;
        this.customerService = customerService;
        this.explainabilityService = explainabilityService;
    }

    @GetMapping
    public String showRetentionCenter(@RequestParam(required = false) RiskLevel riskLevel,
                                      Model model) {
        CustomerService.DashboardStats stats = customerService.getDashboardStats();
        
        List<Customer> customers;
        if (riskLevel != null) {
            customers = customerRepository.findByRiskLevel(riskLevel);
        } else {
            customers = customerRepository.findByRiskLevel(RiskLevel.HIGH);
            if (customers.isEmpty()) {
                customers = customerRepository.findAll(PageRequest.of(0, 30)).getContent();
            }
        }

        List<RetentionAction> recentActions = retentionActionRepository.findAll(PageRequest.of(0, 20)).getContent();

        model.addAttribute("stats", stats);
        model.addAttribute("customers", customers);
        model.addAttribute("selectedRisk", riskLevel != null ? riskLevel.name() : "HIGH");
        model.addAttribute("recentActions", recentActions);
        model.addAttribute("activeNav", "retention");

        return "retention";
    }

    @PostMapping("/action/update-status")
    public String updateActionStatus(@RequestParam Long actionId,
                                     @RequestParam String status,
                                     @RequestParam(required = false) String agentNotes,
                                     RedirectAttributes redirectAttributes) {
        return retentionActionRepository.findById(actionId)
                .map(action -> {
                    action.setStatus(status);
                    if (agentNotes != null && !agentNotes.trim().isEmpty()) {
                        action.setAgentNotes(agentNotes.trim());
                    }
                    action.setActionedAt(LocalDateTime.now());
                    retentionActionRepository.save(action);
                    redirectAttributes.addFlashAttribute("successMessage",
                            "Retention action for " + action.getCustomerName() + " updated to " + status);
                    return "redirect:/retention";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Action not found.");
                    return "redirect:/retention";
                });
    }

    @PostMapping("/generate-for-all")
    public String generateRetentionForAll(RedirectAttributes redirectAttributes) {
        try {
            List<Customer> all = customerRepository.findAll();
            for (Customer c : all) {
                explainabilityService.assessCustomerRiskAndRetention(c);
                customerRepository.save(c);
            }
            redirectAttributes.addFlashAttribute("successMessage",
                    "Regenerated explainable risk profiles & retention strategies for all " + all.size() + " customers using the Java Rule Engine!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed: " + e.getMessage());
        }
        return "redirect:/retention";
    }
}
