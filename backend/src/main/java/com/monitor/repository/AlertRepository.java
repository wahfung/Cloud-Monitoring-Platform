package com.monitor.repository;

import com.monitor.entity.Alert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findByStatusOrderByCreatedAtDesc(String status);
    Page<Alert> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);
    List<Alert> findByResourceTypeAndResourceId(String resourceType, String resourceId);

    @Query("SELECT COUNT(a) FROM Alert a WHERE a.status = 'ACTIVE'")
    long countActiveAlerts();

    @Query("SELECT COUNT(a) FROM Alert a WHERE a.status = 'ACTIVE' AND a.level = :level")
    long countActiveAlertsByLevel(String level);

    List<Alert> findTop10ByOrderByCreatedAtDesc();
}
