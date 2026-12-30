package com.hcl.secaudit.hardened;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HardenedApiController {

    @PreAuthorize("@ownership.canAccessAccount(#accountNumber, authentication)")
    @GetMapping("/api/v1/accounts/{accountNumber}")
    public ResponseEntity<Map<String, String>> getAccount(@PathVariable String accountNumber) {
        return ResponseEntity.ok(Map.of("accountNumber", accountNumber, "status", "ACTIVE"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/api/v1/admin/audit")
    public ResponseEntity<Map<String, String>> adminAudit() {
        return ResponseEntity.ok(Map.of("audit", "restricted-admin-only"));
    }

    @GetMapping("/actuator/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }

    @GetMapping("/actuator/env")
    public ResponseEntity<Map<String, String>> actuatorEnv() {
        return ResponseEntity.ok(Map.of("env", "sensitive"));
    }
}
