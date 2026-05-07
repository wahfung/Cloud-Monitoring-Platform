package com.monitor.repository;

import com.monitor.entity.Host;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface HostRepository extends JpaRepository<Host, Long> {
    Optional<Host> findByInstanceId(String instanceId);
    List<Host> findByStatus(String status);
    List<Host> findByRegion(String region);

    @Query("SELECT COUNT(h) FROM Host h WHERE h.status = :status")
    long countByStatus(String status);

    @Query("SELECT AVG(h.cpuUsage) FROM Host h")
    Double getAverageCpuUsage();

    @Query("SELECT AVG(h.memoryUsage) FROM Host h")
    Double getAverageMemoryUsage();
}
