package com.lucid.guardian.controller;

import com.lucid.guardian.agent.DataGuardianOrchestrator;
import com.lucid.guardian.model.AuditLog;
import com.lucid.guardian.model.AuditLogRepository;
import com.lucid.guardian.model.GuardianDecision;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/guardian")
@Tag(name = "Data Guardian Agent", description = "Lucid Data Guardian Agent API")
public class GuardianController {

    private final DataGuardianOrchestrator orchestrator;
    private final AuditLogRepository auditLogRepository;

    public GuardianController(DataGuardianOrchestrator orchestrator, AuditLogRepository auditLogRepository) {
        this.orchestrator = orchestrator;
        this.auditLogRepository = auditLogRepository;
    }

    @PostMapping("/process")
    @Operation(summary = "Manually trigger the guardian agent for a data event")
    public ResponseEntity<Map<String, String>> processEvent(@RequestBody @NotBlank String eventJson) {
        String result = orchestrator.processEvent(eventJson);
        return ResponseEntity.ok(Map.of("result", result));
    }

    @GetMapping("/audit/{entityId}")
    @Operation(summary = "Get full audit history for a Salesforce entity")
    public ResponseEntity<List<AuditLog>> getAuditHistory(@PathVariable String entityId) {
        List<AuditLog> logs = auditLogRepository.findByEntityIdOrderByCreatedAtDesc(entityId);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/quarantine")
    @Operation(summary = "List all quarantined records pending human review")
    public ResponseEntity<List<AuditLog>> getQuarantinedRecords() {
        List<AuditLog> quarantined = auditLogRepository.findByDecisionOrderByCreatedAtDesc(GuardianDecision.QUARANTINE);
        return ResponseEntity.ok(quarantined);
    }

    @PostMapping("/quarantine/{id}/resolve")
    @Operation(summary = "Resolve a quarantined record — approve or reject it")
    public ResponseEntity<Map<String, String>> resolveQuarantine(
            @PathVariable String id,
            @RequestParam String resolution,
            @RequestParam String resolvedBy
    ) {
        return auditLogRepository.findById(java.util.UUID.fromString(id))
                .map(log -> {
                    log.setDecision(GuardianDecision.valueOf(resolution));
                    log.setResolvedAt(java.time.Instant.now());
                    log.setResolvedBy(resolvedBy);
                    auditLogRepository.save(log);
                    return ResponseEntity.ok(Map.of("resolved", "true", "resolution", resolution));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/health/systems")
    @Operation(summary = "Last seen timestamp per source system")
    public ResponseEntity<Map<String, Object>> systemHealth() {
        List<String> systems = List.of("PARTNER_PORTAL", "LUCID_COM", "SUBSCRIPTION_APP", "LUCID_FINANCE", "SAP");
        Map<String, Object> health = new java.util.LinkedHashMap<>();
        for (String system : systems) {
            List<AuditLog> logs = auditLogRepository.findBySourceSystemOrderByCreatedAtDesc(system);
            health.put(system, logs.isEmpty() ? "NO_EVENTS_YET" : logs.get(0).getCreatedAt().toString());
        }
        return ResponseEntity.ok(health);
    }

    @GetMapping("/metrics/summary")
    @Operation(summary = "Decision summary — approval rate, conflicts, escalations")
    public ResponseEntity<Map<String, Long>> metricsSummary() {
        Map<String, Long> summary = new java.util.LinkedHashMap<>();
        summary.put("APPROVE",           (long) auditLogRepository.findByDecisionOrderByCreatedAtDesc(GuardianDecision.APPROVE).size());
        summary.put("REJECT",            (long) auditLogRepository.findByDecisionOrderByCreatedAtDesc(GuardianDecision.REJECT).size());
        summary.put("QUARANTINE",        (long) auditLogRepository.findByDecisionOrderByCreatedAtDesc(GuardianDecision.QUARANTINE).size());
        summary.put("ESCALATE_TO_HUMAN", (long) auditLogRepository.findByDecisionOrderByCreatedAtDesc(GuardianDecision.ESCALATE_TO_HUMAN).size());
        return ResponseEntity.ok(summary);
    }
}
