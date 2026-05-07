package com.monitor.repository;

import com.monitor.entity.MetricHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MetricHistoryRepository extends JpaRepository<MetricHistory, Long> {
    List<MetricHistory> findByResourceTypeAndResourceIdAndMetricNameAndRecordedAtBetweenOrderByRecordedAtAsc(
        String resourceType, String resourceId, String metricName,
        LocalDateTime start, LocalDateTime end);

    @Query("SELECT m FROM MetricHistory m WHERE m.resourceType = :resourceType " +
           "AND m.resourceId = :resourceId AND m.recordedAt >= :since ORDER BY m.recordedAt ASC")
    List<MetricHistory> findRecentMetrics(String resourceType, String resourceId, LocalDateTime since);

    void deleteByRecordedAtBefore(LocalDateTime before);
}
