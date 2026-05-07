package com.monitor.service;

import com.monitor.dto.DashboardStats;
import com.monitor.repository.AlertRepository;
import com.monitor.repository.DatabaseRepository;
import com.monitor.repository.HostRepository;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final HostRepository hostRepository;
    private final DatabaseRepository databaseRepository;
    private final AlertRepository alertRepository;

    public DashboardService(HostRepository hostRepository, DatabaseRepository databaseRepository,
                           AlertRepository alertRepository) {
        this.hostRepository = hostRepository;
        this.databaseRepository = databaseRepository;
        this.alertRepository = alertRepository;
    }

    public DashboardStats getDashboardStats() {
        return DashboardStats.builder()
            .totalHosts(hostRepository.count())
            .runningHosts(hostRepository.countByStatus("RUNNING"))
            .stoppedHosts(hostRepository.countByStatus("STOPPED"))
            .totalDatabases(databaseRepository.count())
            .healthyDatabases(databaseRepository.countByStatus("HEALTHY"))
            .unhealthyDatabases(databaseRepository.countByStatus("UNHEALTHY"))
            .activeAlerts(alertRepository.countActiveAlerts())
            .criticalAlerts(alertRepository.countActiveAlertsByLevel("CRITICAL"))
            .warningAlerts(alertRepository.countActiveAlertsByLevel("WARNING"))
            .avgCpuUsage(hostRepository.getAverageCpuUsage())
            .avgMemoryUsage(hostRepository.getAverageMemoryUsage())
            .totalConnections(databaseRepository.getTotalActiveConnections())
            .build();
    }
}
