package com.monitor.service;

import com.monitor.entity.Alert;
import com.monitor.repository.AlertRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AlertService {
    private static final Logger logger = LoggerFactory.getLogger(AlertService.class);

    private final AlertRepository alertRepository;

    public AlertService(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    public List<Alert> getAllAlerts() {
        return alertRepository.findAll();
    }

    public List<Alert> getActiveAlerts() {
        return alertRepository.findByStatusOrderByCreatedAtDesc("ACTIVE");
    }

    public Page<Alert> getActiveAlerts(Pageable pageable) {
        return alertRepository.findByStatusOrderByCreatedAtDesc("ACTIVE", pageable);
    }

    public List<Alert> getRecentAlerts() {
        return alertRepository.findTop10ByOrderByCreatedAtDesc();
    }

    public Alert getAlertById(Long id) {
        return alertRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("告警不存在"));
    }

    @Transactional
    public Alert createAlert(Alert alert) {
        logger.info("Creating new alert: {}", alert.getTitle());
        return alertRepository.save(alert);
    }

    @Transactional
    public Alert resolveAlert(Long id, String resolvedBy) {
        Alert alert = getAlertById(id);
        alert.setStatus("RESOLVED");
        alert.setResolvedAt(LocalDateTime.now());
        alert.setResolvedBy(resolvedBy);
        logger.info("Alert resolved: {} by {}", alert.getTitle(), resolvedBy);
        return alertRepository.save(alert);
    }

    public long countActiveAlerts() {
        return alertRepository.countActiveAlerts();
    }

    public long countActiveAlertsByLevel(String level) {
        return alertRepository.countActiveAlertsByLevel(level);
    }
}
