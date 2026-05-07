package com.monitor.service;

import com.monitor.entity.Database;
import com.monitor.entity.MetricHistory;
import com.monitor.repository.DatabaseRepository;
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
public class DatabaseService {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseService.class);

    private final DatabaseRepository databaseRepository;
    private final MetricHistoryRepository metricHistoryRepository;

    public DatabaseService(DatabaseRepository databaseRepository, MetricHistoryRepository metricHistoryRepository) {
        this.databaseRepository = databaseRepository;
        this.metricHistoryRepository = metricHistoryRepository;
    }

    public List<Database> getAllDatabases() {
        return databaseRepository.findAll();
    }

    public Database getDatabaseById(Long id) {
        return databaseRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("数据库实例不存在"));
    }

    public Database getDatabaseByInstanceId(String instanceId) {
        return databaseRepository.findByInstanceId(instanceId)
            .orElseThrow(() -> new RuntimeException("数据库实例不存在"));
    }

    public List<Database> getDatabasesByStatus(String status) {
        return databaseRepository.findByStatus(status);
    }

    @Transactional
    public Database createDatabase(Database database) {
        logger.info("Creating new database instance: {}", database.getName());
        return databaseRepository.save(database);
    }

    @Transactional
    public Database updateDatabase(Long id, Database dbDetails) {
        Database database = getDatabaseById(id);
        database.setName(dbDetails.getName());
        database.setHost(dbDetails.getHost());
        database.setPort(dbDetails.getPort());
        database.setRegion(dbDetails.getRegion());
        database.setStatus(dbDetails.getStatus());
        logger.info("Updated database instance: {}", database.getName());
        return databaseRepository.save(database);
    }

    @Transactional
    public void deleteDatabase(Long id) {
        Database database = getDatabaseById(id);
        logger.info("Deleting database instance: {}", database.getName());
        databaseRepository.delete(database);
    }

    public Map<String, List<MetricHistory>> getDatabaseMetrics(String instanceId, int hours) {
        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        List<MetricHistory> metrics = metricHistoryRepository.findRecentMetrics("DATABASE", instanceId, since);

        return metrics.stream()
            .collect(Collectors.groupingBy(MetricHistory::getMetricName));
    }

    public long countByStatus(String status) {
        return databaseRepository.countByStatus(status);
    }

    public Double getAverageCpuUsage() {
        Double avg = databaseRepository.getAverageCpuUsage();
        return avg != null ? avg : 0.0;
    }

    public Long getTotalActiveConnections() {
        Long total = databaseRepository.getTotalActiveConnections();
        return total != null ? total : 0L;
    }
}
