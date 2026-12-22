package com.churnsense.controller;

import com.churnsense.service.BehaviourAnalysisService;
import com.churnsense.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.Map;

@Controller
public class DashboardController {

    private final CustomerService customerService;
    private final BehaviourAnalysisService behaviourAnalysisService;

    public DashboardController(CustomerService customerService,
                               BehaviourAnalysisService behaviourAnalysisService) {
        this.customerService = customerService;
        this.behaviourAnalysisService = behaviourAnalysisService;
    }

    @GetMapping({"/", "/dashboard"})
    public String showDashboard(Model model) {
        CustomerService.DashboardStats stats = customerService.getDashboardStats();
        BehaviourAnalysisService.SpendingAnalysis spending = behaviourAnalysisService.getSpendingAnalysis();
        BehaviourAnalysisService.SubscriptionAndComplaintsAnalysis subComp = behaviourAnalysisService.getSubscriptionAndComplaintsAnalysis();
        BehaviourAnalysisService.BehaviourTrends trends = behaviourAnalysisService.getBehaviourTrends();

        model.addAttribute("stats", stats);
        model.addAttribute("spending", spending);
        model.addAttribute("subComp", subComp);
        model.addAttribute("trends", trends);
        model.addAttribute("activeNav", "dashboard");

        return "dashboard";
    }

    @GetMapping("/api/dashboard/chart-data")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getDashboardChartData() {
        CustomerService.DashboardStats stats = customerService.getDashboardStats();
        BehaviourAnalysisService.SpendingAnalysis spending = behaviourAnalysisService.getSpendingAnalysis();
        BehaviourAnalysisService.SubscriptionAndComplaintsAnalysis subComp = behaviourAnalysisService.getSubscriptionAndComplaintsAnalysis();
        BehaviourAnalysisService.BehaviourTrends trends = behaviourAnalysisService.getBehaviourTrends();

        Map<String, Object> data = new HashMap<>();
        data.put("stats", stats);
        data.put("spending", spending);
        data.put("subComp", subComp);
        data.put("trends", trends);

        return ResponseEntity.ok(data);
    }
}
