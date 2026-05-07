package com.monitor.controller;

import com.monitor.dto.ApiResponse;
import com.monitor.entity.Alert;
import com.monitor.service.AlertService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Alert>>> getAllAlerts() {
        List<Alert> alerts = alertService.getAllAlerts();
        return ResponseEntity.ok(ApiResponse.success(alerts));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<Page<Alert>>> getActiveAlerts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<Alert> alerts = alertService.getActiveAlerts(PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(alerts));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Alert>> getAlertById(@PathVariable Long id) {
        try {
            Alert alert = alertService.getAlertById(id);
            return ResponseEntity.ok(ApiResponse.success(alert));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{id}/resolve")
    public ResponseEntity<ApiResponse<Alert>> resolveAlert(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            Alert alert = alertService.resolveAlert(id, authentication.getName());
            return ResponseEntity.ok(ApiResponse.success("告警已处理", alert));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
