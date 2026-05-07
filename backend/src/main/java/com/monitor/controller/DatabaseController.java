package com.monitor.controller;

import com.monitor.dto.ApiResponse;
import com.monitor.entity.Database;
import com.monitor.entity.MetricHistory;
import com.monitor.service.DatabaseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/databases")
public class DatabaseController {

    private final DatabaseService databaseService;

    public DatabaseController(DatabaseService databaseService) {
        this.databaseService = databaseService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Database>>> getAllDatabases() {
        List<Database> databases = databaseService.getAllDatabases();
        return ResponseEntity.ok(ApiResponse.success(databases));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Database>> getDatabaseById(@PathVariable Long id) {
        try {
            Database database = databaseService.getDatabaseById(id);
            return ResponseEntity.ok(ApiResponse.success(database));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/instance/{instanceId}")
    public ResponseEntity<ApiResponse<Database>> getDatabaseByInstanceId(@PathVariable String instanceId) {
        try {
            Database database = databaseService.getDatabaseByInstanceId(instanceId);
            return ResponseEntity.ok(ApiResponse.success(database));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<Database>>> getDatabasesByStatus(@PathVariable String status) {
        List<Database> databases = databaseService.getDatabasesByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(databases));
    }

    @GetMapping("/{instanceId}/metrics")
    public ResponseEntity<ApiResponse<Map<String, List<MetricHistory>>>> getDatabaseMetrics(
            @PathVariable String instanceId,
            @RequestParam(defaultValue = "24") int hours) {
        Map<String, List<MetricHistory>> metrics = databaseService.getDatabaseMetrics(instanceId, hours);
        return ResponseEntity.ok(ApiResponse.success(metrics));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Database>> createDatabase(@RequestBody Database database) {
        Database created = databaseService.createDatabase(database);
        return ResponseEntity.ok(ApiResponse.success("数据库实例创建成功", created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Database>> updateDatabase(@PathVariable Long id, @RequestBody Database database) {
        try {
            Database updated = databaseService.updateDatabase(id, database);
            return ResponseEntity.ok(ApiResponse.success("数据库实例更新成功", updated));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDatabase(@PathVariable Long id) {
        try {
            databaseService.deleteDatabase(id);
            return ResponseEntity.ok(ApiResponse.success("数据库实例删除成功", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
