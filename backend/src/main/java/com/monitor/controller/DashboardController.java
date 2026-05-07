package com.monitor.controller;

import com.monitor.dto.ApiResponse;
import com.monitor.dto.DashboardStats;
import com.monitor.entity.Alert;
import com.monitor.service.AlertService;
import com.monitor.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final AlertService alertService;

    public DashboardController(DashboardService dashboardService, AlertService alertService) {
        this.dashboardService = dashboardService;
        this.alertService = alertService;
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DashboardStats>> getStats() {
        DashboardStats stats = dashboardService.getDashboardStats();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    @GetMapping("/alerts/recent")
    public ResponseEntity<ApiResponse<List<Alert>>> getRecentAlerts() {
        List<Alert> alerts = alertService.getRecentAlerts();
        return ResponseEntity.ok(ApiResponse.success(alerts));
    }
}
