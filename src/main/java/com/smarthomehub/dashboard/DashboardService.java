package com.smarthomehub.dashboard;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final DashboardRepository dashboardRepository;

    public DashboardService(
            DashboardRepository dashboardRepository) {

        this.dashboardRepository = dashboardRepository;
    }

    public Map<String, Object> getStatistics() {
        return dashboardRepository.getStatistics();
    }

    public List<Map<String, Object>> getDeviceCategories() {
        return dashboardRepository.getDeviceCategories();
    }

    public List<Map<String, Object>> getRecentEvents() {
        return dashboardRepository.getRecentEvents();
    }
}