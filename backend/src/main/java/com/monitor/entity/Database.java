package com.monitor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "databases")
public class Database {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "instance_id", unique = true, length = 100)
    private String instanceId;

    @Column(length = 50)
    private String host;

    @Column
    private Integer port;

    @Column(length = 50)
    private String region;

    @Column(length = 50)
    private String status;

    @Column(name = "db_type", length = 50)
    private String dbType;

    @Column(length = 20)
    private String version;

    @Column(name = "storage_gb")
    private Integer storageGb;

    @Column(name = "storage_used_gb")
    private Double storageUsedGb;

    @Column(name = "max_connections")
    private Integer maxConnections;

    @Column(name = "active_connections")
    private Integer activeConnections;

    @Column(name = "cpu_usage")
    private Double cpuUsage;

    @Column(name = "memory_usage")
    private Double memoryUsage;

    @Column(name = "iops_read")
    private Long iopsRead;

    @Column(name = "iops_write")
    private Long iopsWrite;

    @Column(name = "qps")
    private Long qps;

    @Column(name = "tps")
    private Long tps;

    @Column(name = "slow_queries")
    private Long slowQueries;

    @Column(name = "replication_lag")
    private Long replicationLag;

    @Column(name = "last_backup")
    private LocalDateTime lastBackup;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
