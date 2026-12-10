package com.smarthomehub.reporting;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    // REPORTING PAGE

    @GetMapping
    public String showReports(Model model) {

        model.addAttribute(
                "monthlyEvents",
                reportService.getMonthlyEventsByCategory()
        );

        model.addAttribute(
                "averageReadings",
                reportService.getAverageReadingsPerDevice()
        );

        model.addAttribute(
                "topDevices",
                reportService.getTopDevicesByEvents()
        );

        model.addAttribute(
                "customerCosts",
                reportService.getCustomersByMonthlyCost()
        );

        model.addAttribute(
                "customerRules",
                reportService.getRulesPerCustomer()
        );

        return "reporting/index";
    }
}