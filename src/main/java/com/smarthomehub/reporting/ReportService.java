package com.smarthomehub.reporting;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    private final ReportRepository reportRepository;

    public ReportService(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    // EVENTS PER DEVICE CATEGORY PER MONTH

    public List<Map<String, Object>> getMonthlyEventsByCategory() {
        return reportRepository.getMonthlyEventsByCategory();
    }

    // AVERAGE NUMBER OF READINGS PER DEVICE

    public Map<String, Object> getAverageReadingsPerDevice() {
        return reportRepository.getAverageReadingsPerDevice();
    }

    // TOP 10 DEVICES BY NUMBER OF EVENTS

    public List<Map<String, Object>> getTopDevicesByEvents() {
        return reportRepository.getTopDevicesByEvents();
    }

    // CUSTOMERS WITH HIGHEST MONTHLY COST

    public List<Map<String, Object>> getCustomersByMonthlyCost() {
        return reportRepository.getCustomersByMonthlyCost();
    }

    // NUMBER OF RULES PER CUSTOMER

    public List<Map<String, Object>> getRulesPerCustomer() {
        return reportRepository.getRulesPerCustomer();
    }
}