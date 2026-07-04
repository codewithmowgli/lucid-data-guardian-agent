package com.lucid.guardian.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "guardian_audit_log")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String eventId;

    @Column(nullable = false)
    private String sourceSystem;

    @Column(nullable = false)
    private String entityType;

    private String entityId;

    @Column(nullable = false)
    private String action;

    @Column(columnDefinition = "TEXT")
    private String incomingPayload;

    @Column(columnDefinition = "TEXT")
    private String sfSnapshot;

    @Column(columnDefinition = "TEXT")
    private String conflictsDetected;

    @Column(columnDefinition = "TEXT")
    private String llmReasoning;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private GuardianDecision decision;

    @Column(columnDefinition = "TEXT")
    private String decisionDetail;

    private String sfRecordId;
    private String jiraTicketId;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    private Instant resolvedAt;
    private String resolvedBy;

    // Getters and Setters
    public UUID getId() { return id; }
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public String getSourceSystem() { return sourceSystem; }
    public void setSourceSystem(String sourceSystem) { this.sourceSystem = sourceSystem; }
    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType = entityType; }
    public String getEntityId() { return entityId; }
    public void setEntityId(String entityId) { this.entityId = entityId; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getIncomingPayload() { return incomingPayload; }
    public void setIncomingPayload(String incomingPayload) { this.incomingPayload = incomingPayload; }
    public String getSfSnapshot() { return sfSnapshot; }
    public void setSfSnapshot(String sfSnapshot) { this.sfSnapshot = sfSnapshot; }
    public String getConflictsDetected() { return conflictsDetected; }
    public void setConflictsDetected(String conflictsDetected) { this.conflictsDetected = conflictsDetected; }
    public String getLlmReasoning() { return llmReasoning; }
    public void setLlmReasoning(String llmReasoning) { this.llmReasoning = llmReasoning; }
    public GuardianDecision getDecision() { return decision; }
    public void setDecision(GuardianDecision decision) { this.decision = decision; }
    public String getDecisionDetail() { return decisionDetail; }
    public void setDecisionDetail(String decisionDetail) { this.decisionDetail = decisionDetail; }
    public String getSfRecordId() { return sfRecordId; }
    public void setSfRecordId(String sfRecordId) { this.sfRecordId = sfRecordId; }
    public String getJiraTicketId() { return jiraTicketId; }
    public void setJiraTicketId(String jiraTicketId) { this.jiraTicketId = jiraTicketId; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(Instant resolvedAt) { this.resolvedAt = resolvedAt; }
    public String getResolvedBy() { return resolvedBy; }
    public void setResolvedBy(String resolvedBy) { this.resolvedBy = resolvedBy; }
}
