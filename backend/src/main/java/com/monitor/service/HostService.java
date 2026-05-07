package com.monitor.service;

import com.monitor.entity.Host;
import com.monitor.entity.MetricHistory;
import com.monitor.repository.HostRepository;
import com.monitor.repository.MetricHistoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HostService {
    private static final Logger logger = LoggerFactory.getLogger(HostService.class);

    private final HostRepository hostRepository;
    private final MetricHistoryRepository metricHistoryRepository;

    public HostService(HostRepository hostRepository, MetricHistoryRepository metricHistoryRepository) {
        this.hostRepository = hostRepository;
        this.metricHistoryRepository = metricHistoryRepository;
    }

    public List<Host> getAllHosts() {
        return hostRepository.findAll();
    }

    public Host getHostById(Long id) {
        return hostRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("主机不存在"));
    }

    public Host getHostByInstanceId(String instanceId) {
        return hostRepository.findByInstanceId(instanceId)
            .orElseThrow(() -> new RuntimeException("主机不存在"));
    }

    public List<Host> getHostsByStatus(String status) {
        return hostRepository.findByStatus(status);
    }

    public List<Host> getHostsByRegion(String region) {
        return hostRepository.findByRegion(region);
    }

    @Transactional
    public Host createHost(Host host) {
        logger.info("Creating new host: {}", host.getName());
        return hostRepository.save(host);
    }

    @Transactional
    public Host updateHost(Long id, Host hostDetails) {
        Host host = getHostById(id);
        host.setName(hostDetails.getName());
        host.setIpAddress(hostDetails.getIpAddress());
        host.setPrivateIp(hostDetails.getPrivateIp());
        host.setRegion(hostDetails.getRegion());
        host.setStatus(hostDetails.getStatus());
        host.setInstanceType(hostDetails.getInstanceType());
        logger.info("Updated host: {}", host.getName());
        return hostRepository.save(host);
    }

    @Transactional
    public void deleteHost(Long id) {
        Host host = getHostById(id);
        logger.info("Deleting host: {}", host.getName());
        hostRepository.delete(host);
    }

    public Map<String, List<MetricHistory>> getHostMetrics(String instanceId, int hours) {
        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        List<MetricHistory> metrics = metricHistoryRepository.findRecentMetrics("HOST", instanceId, since);

        return metrics.stream()
            .collect(Collectors.groupingBy(MetricHistory::getMetricName));
    }

    public long countByStatus(String status) {
        return hostRepository.countByStatus(status);
    }

    public Double getAverageCpuUsage() {
        Double avg = hostRepository.getAverageCpuUsage();
        return avg != null ? avg : 0.0;
    }

    public Double getAverageMemoryUsage() {
        Double avg = hostRepository.getAverageMemoryUsage();
        return avg != null ? avg : 0.0;
    }
}
