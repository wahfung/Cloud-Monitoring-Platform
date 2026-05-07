package com.monitor.dto;

import lombok.Data;
import lombok.Builder;

@Data
@Builder
public class DashboardStats {
    private long totalHosts;
    private long runningHosts;
    private long stoppedHosts;
    private long totalDatabases;
    private long healthyDatabases;
    private long unhealthyDatabases;
    private long activeAlerts;
    private long criticalAlerts;
    private long warningAlerts;
    private Double avgCpuUsage;
    private Double avgMemoryUsage;
    private Long totalConnections;
}
