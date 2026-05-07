package com.monitor.config;

import com.monitor.entity.*;
import com.monitor.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

@Component
public class DataInitializer implements CommandLineRunner {
    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final HostRepository hostRepository;
    private final DatabaseRepository databaseRepository;
    private final AlertRepository alertRepository;
    private final MetricHistoryRepository metricHistoryRepository;
    private final PasswordEncoder passwordEncoder;
    private final Random random = new Random();

    public DataInitializer(UserRepository userRepository, HostRepository hostRepository,
                          DatabaseRepository databaseRepository, AlertRepository alertRepository,
                          MetricHistoryRepository metricHistoryRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.hostRepository = hostRepository;
        this.databaseRepository = databaseRepository;
        this.alertRepository = alertRepository;
        this.metricHistoryRepository = metricHistoryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        initUsers();
        initHosts();
        initDatabases();
        initAlerts();
        initMetricHistory();
        logger.info("Data initialization completed successfully");
    }

    private void initUsers() {
        if (userRepository.count() > 0) return;

        List<User> users = Arrays.asList(
            createUser("admin", "123456", "系统管理员", "admin@huawei.com", "ADMIN"),
            createUser("operator", "123456", "运维工程师", "operator@huawei.com", "OPERATOR"),
            createUser("viewer", "123456", "只读用户", "viewer@huawei.com", "VIEWER")
        );
        userRepository.saveAll(users);
        logger.info("Initialized {} users", users.size());
    }

    private User createUser(String username, String password, String nickname, String email, String role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(nickname);
        user.setEmail(email);
        user.setRole(role);
        user.setEnabled(true);
        return user;
    }

    private void initHosts() {
        if (hostRepository.count() > 0) return;

        String[] regions = {"cn-north-4", "cn-east-3", "cn-south-1"};
        String[] zones = {"az1", "az2", "az3"};
        String[] types = {"s6.large.2", "s6.xlarge.2", "c6.2xlarge.4", "m6.4xlarge.8"};
        String[] osTypes = {"CentOS 7.9", "Ubuntu 22.04", "EulerOS 2.10"};

        List<Host> hosts = Arrays.asList(
            createHost("hw-web-prod-01", "i-0a1b2c3d4e5f60001", "120.92.18.101", "192.168.1.11", regions[0], zones[0], "RUNNING", types[0], osTypes[0], 2, 4, 100, 45.6, 62.3, 35.2),
            createHost("hw-web-prod-02", "i-0a1b2c3d4e5f60002", "120.92.18.102", "192.168.1.12", regions[0], zones[1], "RUNNING", types[1], osTypes[0], 4, 8, 200, 72.8, 78.5, 45.8),
            createHost("hw-api-prod-01", "i-0a1b2c3d4e5f60003", "120.92.19.103", "192.168.2.11", regions[0], zones[0], "RUNNING", types[2], osTypes[1], 8, 16, 500, 58.2, 55.7, 28.9),
            createHost("hw-api-prod-02", "i-0a1b2c3d4e5f60004", "120.92.19.104", "192.168.2.12", regions[0], zones[2], "RUNNING", types[2], osTypes[1], 8, 16, 500, 35.4, 42.1, 32.6),
            createHost("hw-cache-prod-01", "i-0a1b2c3d4e5f60005", "120.92.20.105", "192.168.3.11", regions[1], zones[0], "RUNNING", types[3], osTypes[2], 16, 64, 1000, 25.3, 85.2, 15.4),
            createHost("hw-worker-prod-01", "i-0a1b2c3d4e5f60006", "120.92.21.106", "192.168.4.11", regions[1], zones[1], "RUNNING", types[1], osTypes[0], 4, 8, 200, 88.9, 72.4, 55.3),
            createHost("hw-worker-prod-02", "i-0a1b2c3d4e5f60007", "120.92.21.107", "192.168.4.12", regions[2], zones[0], "STOPPED", types[1], osTypes[0], 4, 8, 200, 0.0, 0.0, 48.7),
            createHost("hw-monitor-prod-01", "i-0a1b2c3d4e5f60008", "120.92.22.108", "192.168.5.11", regions[2], zones[1], "RUNNING", types[0], osTypes[2], 2, 4, 100, 32.1, 48.6, 22.1)
        );
        hostRepository.saveAll(hosts);
        logger.info("Initialized {} hosts", hosts.size());
    }

    private Host createHost(String name, String instanceId, String ip, String privateIp, String region,
                           String az, String status, String type, String os, int cpu, int mem, int disk,
                           double cpuUsage, double memUsage, double diskUsage) {
        Host host = new Host();
        host.setName(name);
        host.setInstanceId(instanceId);
        host.setIpAddress(ip);
        host.setPrivateIp(privateIp);
        host.setRegion(region);
        host.setAvailabilityZone(az);
        host.setStatus(status);
        host.setInstanceType(type);
        host.setOsType(os);
        host.setCpuCores(cpu);
        host.setMemoryGb(mem);
        host.setDiskGb(disk);
        host.setCpuUsage(cpuUsage);
        host.setMemoryUsage(memUsage);
        host.setDiskUsage(diskUsage);
        host.setNetworkIn(random.nextLong(1000000, 50000000));
        host.setNetworkOut(random.nextLong(500000, 30000000));
        host.setLastHeartbeat(LocalDateTime.now().minusMinutes(random.nextInt(5)));
        return host;
    }

    private void initDatabases() {
        if (databaseRepository.count() > 0) return;

        List<Database> databases = Arrays.asList(
            createDatabase("hw-pgsql-master", "rds-pg-0001", "192.168.10.1", 5432, "cn-north-4", "HEALTHY", "PostgreSQL", "14.5", 500, 156.8, 1000, 245, 42.3, 58.7, 2500L, 1800L, 1520L, 680L, 3L, 0L),
            createDatabase("hw-pgsql-replica", "rds-pg-0002", "192.168.10.2", 5432, "cn-north-4", "HEALTHY", "PostgreSQL", "14.5", 500, 156.2, 1000, 180, 38.5, 52.4, 1800L, 200L, 1450L, 120L, 1L, 50L),
            createDatabase("hw-pgsql-analytics", "rds-pg-0003", "192.168.11.1", 5432, "cn-east-3", "HEALTHY", "PostgreSQL", "15.2", 1000, 423.5, 500, 85, 65.8, 72.1, 5200L, 3800L, 2800L, 1200L, 12L, 0L),
            createDatabase("hw-pgsql-log", "rds-pg-0004", "192.168.12.1", 5432, "cn-south-1", "WARNING", "PostgreSQL", "14.5", 2000, 1856.3, 200, 45, 78.9, 88.5, 8500L, 7200L, 950L, 420L, 28L, 0L),
            createDatabase("hw-pgsql-test", "rds-pg-0005", "192.168.13.1", 5432, "cn-north-4", "HEALTHY", "PostgreSQL", "16.0", 100, 23.4, 100, 12, 15.2, 22.8, 320L, 180L, 85L, 45L, 0L, 0L)
        );
        databaseRepository.saveAll(databases);
        logger.info("Initialized {} databases", databases.size());
    }

    private Database createDatabase(String name, String instanceId, String host, int port, String region,
                                    String status, String dbType, String version, int storage, double storageUsed,
                                    int maxConn, int activeConn, double cpuUsage, double memUsage,
                                    Long iopsRead, Long iopsWrite, Long qps, Long tps, Long slowQueries, Long repLag) {
        Database db = new Database();
        db.setName(name);
        db.setInstanceId(instanceId);
        db.setHost(host);
        db.setPort(port);
        db.setRegion(region);
        db.setStatus(status);
        db.setDbType(dbType);
        db.setVersion(version);
        db.setStorageGb(storage);
        db.setStorageUsedGb(storageUsed);
        db.setMaxConnections(maxConn);
        db.setActiveConnections(activeConn);
        db.setCpuUsage(cpuUsage);
        db.setMemoryUsage(memUsage);
        db.setIopsRead(iopsRead);
        db.setIopsWrite(iopsWrite);
        db.setQps(qps);
        db.setTps(tps);
        db.setSlowQueries(slowQueries);
        db.setReplicationLag(repLag);
        db.setLastBackup(LocalDateTime.now().minusHours(random.nextInt(24)));
        return db;
    }

    private void initAlerts() {
        if (alertRepository.count() > 0) return;

        List<Alert> alerts = Arrays.asList(
            createAlert("主机CPU使用率过高", "主机 hw-worker-prod-01 CPU使用率达到88.9%，超过告警阈值80%", "WARNING", "CPU", "HOST", "i-0a1b2c3d4e5f60006", "hw-worker-prod-01", "ACTIVE"),
            createAlert("数据库存储空间不足", "数据库 hw-pgsql-log 存储使用率达到92.8%，请及时扩容", "CRITICAL", "STORAGE", "DATABASE", "rds-pg-0004", "hw-pgsql-log", "ACTIVE"),
            createAlert("数据库内存使用率过高", "数据库 hw-pgsql-log 内存使用率达到88.5%", "WARNING", "MEMORY", "DATABASE", "rds-pg-0004", "hw-pgsql-log", "ACTIVE"),
            createAlert("慢查询数量增加", "数据库 hw-pgsql-log 过去1小时内慢查询数量达到28条", "WARNING", "SLOW_QUERY", "DATABASE", "rds-pg-0004", "hw-pgsql-log", "ACTIVE"),
            createAlert("主机内存使用率过高", "主机 hw-cache-prod-01 内存使用率达到85.2%", "WARNING", "MEMORY", "HOST", "i-0a1b2c3d4e5f60005", "hw-cache-prod-01", "ACTIVE"),
            createAlert("主机磁盘使用率告警", "主机 hw-worker-prod-01 磁盘使用率达到55.3%", "INFO", "DISK", "HOST", "i-0a1b2c3d4e5f60006", "hw-worker-prod-01", "RESOLVED"),
            createAlert("数据库连接数接近上限", "数据库 hw-pgsql-master 活跃连接数245，接近最大值1000", "INFO", "CONNECTION", "DATABASE", "rds-pg-0001", "hw-pgsql-master", "RESOLVED")
        );
        alertRepository.saveAll(alerts);
        logger.info("Initialized {} alerts", alerts.size());
    }

    private Alert createAlert(String title, String content, String level, String type,
                             String resourceType, String resourceId, String resourceName, String status) {
        Alert alert = new Alert();
        alert.setTitle(title);
        alert.setContent(content);
        alert.setLevel(level);
        alert.setType(type);
        alert.setResourceType(resourceType);
        alert.setResourceId(resourceId);
        alert.setResourceName(resourceName);
        alert.setStatus(status);
        if ("RESOLVED".equals(status)) {
            alert.setResolvedAt(LocalDateTime.now().minusHours(random.nextInt(12)));
            alert.setResolvedBy("admin");
        }
        return alert;
    }

    private void initMetricHistory() {
        if (metricHistoryRepository.count() > 0) return;

        LocalDateTime now = LocalDateTime.now();
        List<Host> hosts = hostRepository.findAll();
        List<Database> databases = databaseRepository.findAll();

        for (Host host : hosts) {
            if ("RUNNING".equals(host.getStatus())) {
                for (int i = 24; i >= 0; i--) {
                    LocalDateTime time = now.minusHours(i);
                    saveMetric("HOST", host.getInstanceId(), "cpu_usage", host.getCpuUsage() + random.nextDouble(-10, 10), "%", time);
                    saveMetric("HOST", host.getInstanceId(), "memory_usage", host.getMemoryUsage() + random.nextDouble(-8, 8), "%", time);
                    saveMetric("HOST", host.getInstanceId(), "disk_usage", host.getDiskUsage() + random.nextDouble(-2, 2), "%", time);
                    saveMetric("HOST", host.getInstanceId(), "network_in", (double) (host.getNetworkIn() + random.nextLong(-5000000, 5000000)), "bytes", time);
                    saveMetric("HOST", host.getInstanceId(), "network_out", (double) (host.getNetworkOut() + random.nextLong(-3000000, 3000000)), "bytes", time);
                }
            }
        }

        for (Database db : databases) {
            for (int i = 24; i >= 0; i--) {
                LocalDateTime time = now.minusHours(i);
                saveMetric("DATABASE", db.getInstanceId(), "cpu_usage", db.getCpuUsage() + random.nextDouble(-10, 10), "%", time);
                saveMetric("DATABASE", db.getInstanceId(), "memory_usage", db.getMemoryUsage() + random.nextDouble(-8, 8), "%", time);
                saveMetric("DATABASE", db.getInstanceId(), "connections", (double) (db.getActiveConnections() + random.nextInt(-30, 30)), "count", time);
                saveMetric("DATABASE", db.getInstanceId(), "qps", (double) (db.getQps() + random.nextLong(-200, 200)), "count/s", time);
                saveMetric("DATABASE", db.getInstanceId(), "tps", (double) (db.getTps() + random.nextLong(-100, 100)), "count/s", time);
            }
        }

        logger.info("Initialized metric history data");
    }

    private void saveMetric(String resourceType, String resourceId, String metricName, Double value, String unit, LocalDateTime time) {
        MetricHistory metric = new MetricHistory();
        metric.setResourceType(resourceType);
        metric.setResourceId(resourceId);
        metric.setMetricName(metricName);
        metric.setMetricValue(Math.max(0, value));
        metric.setUnit(unit);
        metric.setRecordedAt(time);
        metricHistoryRepository.save(metric);
    }
}
