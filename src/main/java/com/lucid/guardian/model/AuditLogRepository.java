package com.lucid.guardian.model;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {
    List<AuditLog> findByEntityIdOrderByCreatedAtDesc(String entityId);
    List<AuditLog> findByDecisionOrderByCreatedAtDesc(GuardianDecision decision);
    List<AuditLog> findBySourceSystemOrderByCreatedAtDesc(String sourceSystem);
}
