package com.lucid.guardian.tools;

import com.lucid.guardian.model.AuditLog;
import com.lucid.guardian.model.AuditLogRepository;
import com.lucid.guardian.model.GuardianDecision;
import dev.langchain4j.agent.tool.Tool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class AuditTool {

    private static final Logger log = LoggerFactory.getLogger(AuditTool.class);
    private final AuditLogRepository auditLogRepository;

    public AuditTool(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Tool("Create a full audit log entry with the LLM reasoning trace and final decision. Always call this for every event.")
    public String createAuditEntry(
            String eventId,
            String sourceSystem,
            String entityType,
            String entityId,
            String action,
            String incomingPayload,
            String sfSnapshot,
            String conflictsJson,
            String llmReasoning,
            String decision,
            String decisionDetail
    ) {
        log.info("[AUDIT-TOOL] Creating audit entry: eventId={}, decision={}", eventId, decision);

        AuditLog auditLog = new AuditLog();
        auditLog.setEventId(eventId);
        auditLog.setSourceSystem(sourceSystem);
        auditLog.setEntityType(entityType);
        auditLog.setEntityId(entityId);
        auditLog.setAction(action);
        auditLog.setIncomingPayload(incomingPayload);
        auditLog.setSfSnapshot(sfSnapshot);
        auditLog.setConflictsDetected(conflictsJson);
        auditLog.setLlmReasoning(llmReasoning);
        auditLog.setDecision(GuardianDecision.valueOf(decision));
        auditLog.setDecisionDetail(decisionDetail);

        AuditLog saved = auditLogRepository.save(auditLog);
        log.info("[AUDIT-TOOL] Audit entry saved: id={}", saved.getId());

        return "{\"success\": true, \"auditId\": \"" + saved.getId() + "\"}";
    }

    @Tool("Quarantine a record that has conflicts requiring human review. Stores it with reason for later resolution.")
    public String quarantineRecord(String entityId, String sourceSystem, String reason, String payloadJson) {
        log.warn("[AUDIT-TOOL] QUARANTINING record: entityId={}, source={}, reason={}", entityId, sourceSystem, reason);

        AuditLog quarantine = new AuditLog();
        quarantine.setEventId("QUARANTINE-" + System.currentTimeMillis());
        quarantine.setSourceSystem(sourceSystem);
        quarantine.setEntityType("QUARANTINED");
        quarantine.setEntityId(entityId);
        quarantine.setAction("QUARANTINE");
        quarantine.setIncomingPayload(payloadJson);
        quarantine.setDecision(GuardianDecision.QUARANTINE);
        quarantine.setDecisionDetail(reason);

        auditLogRepository.save(quarantine);

        return "{\"quarantined\": true, \"entityId\": \"" + entityId + "\", \"reason\": \"" + reason + "\"}";
    }

    @Tool("Retrieve the full audit history for a specific Salesforce entity ID.")
    public String getAuditHistory(String entityId) {
        log.info("[AUDIT-TOOL] Fetching audit history for entityId={}", entityId);
        List<AuditLog> logs = auditLogRepository.findByEntityIdOrderByCreatedAtDesc(entityId);
        return "{\"entityId\": \"" + entityId + "\", \"totalEvents\": " + logs.size() + ", \"history\": \"see database\"}";
    }
}
