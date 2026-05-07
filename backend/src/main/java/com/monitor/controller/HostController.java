package com.monitor.controller;

import com.monitor.dto.ApiResponse;
import com.monitor.entity.Host;
import com.monitor.entity.MetricHistory;
import com.monitor.service.HostService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/hosts")
public class HostController {

    private final HostService hostService;

    public HostController(HostService hostService) {
        this.hostService = hostService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Host>>> getAllHosts() {
        List<Host> hosts = hostService.getAllHosts();
        return ResponseEntity.ok(ApiResponse.success(hosts));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Host>> getHostById(@PathVariable Long id) {
        try {
            Host host = hostService.getHostById(id);
            return ResponseEntity.ok(ApiResponse.success(host));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/instance/{instanceId}")
    public ResponseEntity<ApiResponse<Host>> getHostByInstanceId(@PathVariable String instanceId) {
        try {
            Host host = hostService.getHostByInstanceId(instanceId);
            return ResponseEntity.ok(ApiResponse.success(host));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<Host>>> getHostsByStatus(@PathVariable String status) {
        List<Host> hosts = hostService.getHostsByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(hosts));
    }

    @GetMapping("/region/{region}")
    public ResponseEntity<ApiResponse<List<Host>>> getHostsByRegion(@PathVariable String region) {
        List<Host> hosts = hostService.getHostsByRegion(region);
        return ResponseEntity.ok(ApiResponse.success(hosts));
    }

    @GetMapping("/{instanceId}/metrics")
    public ResponseEntity<ApiResponse<Map<String, List<MetricHistory>>>> getHostMetrics(
            @PathVariable String instanceId,
            @RequestParam(defaultValue = "24") int hours) {
        Map<String, List<MetricHistory>> metrics = hostService.getHostMetrics(instanceId, hours);
        return ResponseEntity.ok(ApiResponse.success(metrics));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Host>> createHost(@RequestBody Host host) {
        Host created = hostService.createHost(host);
        return ResponseEntity.ok(ApiResponse.success("主机创建成功", created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Host>> updateHost(@PathVariable Long id, @RequestBody Host host) {
        try {
            Host updated = hostService.updateHost(id, host);
            return ResponseEntity.ok(ApiResponse.success("主机更新成功", updated));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteHost(@PathVariable Long id) {
        try {
            hostService.deleteHost(id);
            return ResponseEntity.ok(ApiResponse.success("主机删除成功", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
