package com.churnsense.controller;

import com.churnsense.model.Customer;
import com.churnsense.model.RiskLevel;
import com.churnsense.repository.CustomerRepository;
import com.churnsense.rule.ChurnRiskRuleEngine;
import com.churnsense.rule.RiskRule;
import com.churnsense.service.CustomerService;
import com.churnsense.service.ExplainabilityAndRetentionService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/risk-analysis")
public class RiskAnalysisController {

    private final ChurnRiskRuleEngine ruleEngine;
    private final CustomerRepository customerRepository;
    private final CustomerService customerService;
    private final ExplainabilityAndRetentionService explainabilityService;

    public RiskAnalysisController(ChurnRiskRuleEngine ruleEngine,
                                  CustomerRepository customerRepository,
                                  CustomerService customerService,
                                  ExplainabilityAndRetentionService explainabilityService) {
        this.ruleEngine = ruleEngine;
        this.customerRepository = customerRepository;
        this.customerService = customerService;
        this.explainabilityService = explainabilityService;
    }

    @GetMapping
    public String showRiskAnalysisHub(Model model) {
        List<RiskRule> registeredRules = ruleEngine.getRegisteredRules();
        CustomerService.DashboardStats stats = customerService.getDashboardStats();

        model.addAttribute("rules", registeredRules);
        model.addAttribute("stats", stats);
        model.addAttribute("activeNav", "risk-analysis");

        return "risk-analysis";
    }

    @PostMapping("/recalculate")
    public String recalculateAll(RedirectAttributes redirectAttributes) {
        try {
            int updated = customerService.batchAssessAll();
            redirectAttributes.addFlashAttribute("successMessage",
                    "Successfully recalculated rule-based churn risk scores for all " + updated + " customers using pure Java business rules!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Recalculation error: " + e.getMessage());
        }
        return "redirect:/risk-analysis";
    }

    @PostMapping("/simulate")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> simulateCustomerRisk(@RequestBody Customer simulatedCustomer) {
        Map<String, Object> response = new HashMap<>();
        try {
            ChurnRiskRuleEngine.EvaluationSummary summary = ruleEngine.evaluate(simulatedCustomer);
            ExplainabilityAndRetentionService.RetentionOffer offer = 
                    explainabilityService.generateRetentionStrategy(simulatedCustomer, summary.getRiskLevel(), summary.getRiskScore());

            response.put("success", true);
            response.put("riskScore", summary.getRiskScore());
            response.put("riskLevel", summary.getRiskLevel().name());
            response.put("riskLevelDisplayName", summary.getRiskLevel().getDisplayName());
            response.put("riskLevelColor", summary.getRiskLevel().getColorHex());
            response.put("contributingFactors", summary.getContributingFactors());
            response.put("explanation", summary.getExplanation());
            response.put("firedRules", summary.getFiredRules());
            response.put("retentionStrategy", offer.getStrategicSummary());
            response.put("discountOffer", offer.getDiscountOffer());
            response.put("loyaltyBenefit", offer.getLoyaltyBenefit());
            response.put("prioritySupport", offer.getPrioritySupport());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
