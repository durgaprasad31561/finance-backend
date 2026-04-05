package com.finance.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    /**
     * GET /api/health
     * Public endpoint to verify the server is running.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "Finance Backend API",
                "timestamp", LocalDateTime.now().toString(),
                "endpoints", Map.of(
                        "auth", "/api/auth/login  [POST]  /api/auth/register  [POST]",
                        "records", "/api/records  [GET, POST]",
                        "dashboard", "/api/dashboard/summary  [GET]",
                        "users", "/api/users  [GET, POST]  (ADMIN only)"
                )
        ));
    }
}
