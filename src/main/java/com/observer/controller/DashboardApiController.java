package com.observer.controller;

import com.observer.service.GatewayService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST API consumed by the dashboard frontend via AJAX.
 * Read-only — all endpoints are GET.
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardApiController {

    private final GatewayService gatewayService;

    public DashboardApiController(GatewayService gatewayService) {
        this.gatewayService = gatewayService;
    }

    /**
     * Returns all data for a single server in one call.
     */
    @GetMapping("/server/{id}")
    public ResponseEntity<Map<String, Object>> getServerData(@PathVariable int id) {
        if (id < 1 || id > 4) {
            return ResponseEntity.badRequest().build();
        }

        Map<String, Object> data = new HashMap<>();
        data.put("info", gatewayService.getNodeInfo(id));
        data.put("registeredUsers", gatewayService.getRegisteredUsers(id));
        data.put("activeUsers", gatewayService.getActiveUsers(id));
        data.put("messages", gatewayService.getMessages(id));
        data.put("documents", gatewayService.getDocuments(id));

        return ResponseEntity.ok(data);
    }

    /**
     * Returns a summary of all 4 servers at once.
     */
    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllServersData() {
        Map<String, Object> all = new HashMap<>();
        for (int i = 1; i <= 4; i++) {
            Map<String, Object> serverData = new HashMap<>();
            serverData.put("info", gatewayService.getNodeInfo(i));
            serverData.put("registeredUsers", gatewayService.getRegisteredUsers(i));
            serverData.put("activeUsers", gatewayService.getActiveUsers(i));
            serverData.put("messages", gatewayService.getMessages(i));
            serverData.put("documents", gatewayService.getDocuments(i));
            all.put("server" + i, serverData);
        }
        return ResponseEntity.ok(all);
    }
}
