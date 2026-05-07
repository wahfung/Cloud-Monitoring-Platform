package com.monitor.repository;

import com.monitor.entity.Database;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DatabaseRepository extends JpaRepository<Database, Long> {
    Optional<Database> findByInstanceId(String instanceId);
    List<Database> findByStatus(String status);
    List<Database> findByDbType(String dbType);

    @Query("SELECT COUNT(d) FROM Database d WHERE d.status = :status")
    long countByStatus(String status);

    @Query("SELECT AVG(d.cpuUsage) FROM Database d")
    Double getAverageCpuUsage();

    @Query("SELECT SUM(d.activeConnections) FROM Database d")
    Long getTotalActiveConnections();
}
