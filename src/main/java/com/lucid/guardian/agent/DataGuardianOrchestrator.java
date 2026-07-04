package com.lucid.guardian.agent;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lucid.guardian.model.GuardianEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class DataGuardianOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(DataGuardianOrchestrator.class);

    private final DataGuardianAgent agent;
    private final ObjectMapper objectMapper;

    public DataGuardianOrchestrator(DataGuardianAgent agent, ObjectMapper objectMapper) {
        this.agent = agent;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${guardian.kafka.topic}", groupId = "${spring.kafka.consumer.group-id}")
    public void onEvent(String eventJson) {
        log.info("[ORCHESTRATOR] Received event from Kafka: {}", eventJson);
        processEvent(eventJson);
    }

    public String processEvent(String eventJson) {
        log.info("[ORCHESTRATOR] ═══════════════════════════════════════════");
        log.info("[ORCHESTRATOR] Processing Guardian Event...");

        try {
            GuardianEvent event = objectMapper.readValue(eventJson, GuardianEvent.class);
            log.info("[ORCHESTRATOR] Source: {} | Entity: {} | ID: {} | Action: {}",
                    event.sourceSystem(), event.entityType(), event.entityId(), event.action());

            String result = agent.processEvent(eventJson);

            log.info("[ORCHESTRATOR] ✅ Agent decision complete.");
            log.info("[ORCHESTRATOR] Result: {}", result);
            log.info("[ORCHESTRATOR] ═══════════════════════════════════════════");

            return result;

        } catch (Exception e) {
            log.error("[ORCHESTRATOR] ❌ Failed to process event: {}", e.getMessage(), e);
            return "{\"error\": \"Failed to process event: " + e.getMessage() + "\"}";
        }
    }
}
