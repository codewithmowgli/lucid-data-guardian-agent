package com.lucid.guardian.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.agent.tool.Tool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ValidationTool {

    private static final Logger log = LoggerFactory.getLogger(ValidationTool.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Tool("Validate incoming payload against Salesforce schema and Lucid business rules. Returns validation result with errors.")
    public String validatePayload(String sourceSystem, String entityType, String payloadJson) {
        log.info("[VALIDATION-TOOL] Validating payload: source={}, entity={}", sourceSystem, entityType);

        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        try {
            JsonNode payload = objectMapper.readTree(payloadJson);

            // Common required fields
            if (!payload.has("entityId") || payload.get("entityId").asText().isBlank()) {
                errors.add("Missing required field: entityId");
            }
            if (!payload.has("timestamp") || payload.get("timestamp").asText().isBlank()) {
                errors.add("Missing required field: timestamp");
            }

            // Entity-specific validations
            switch (entityType.toUpperCase()) {
                case "LEAD" -> validateLead(payload, errors, warnings);
                case "ORDER" -> validateOrder(payload, errors, warnings);
                case "INVOICE" -> validateInvoice(payload, errors, warnings);
                case "SUBSCRIPTION" -> validateSubscription(payload, errors, warnings);
                case "VEHICLE_CONFIG" -> validateVehicleConfig(payload, errors, warnings);
                default -> errors.add("Unknown entity type: " + entityType);
            }

            // Source system specific rules
            if ("SAP".equals(sourceSystem) && entityType.equalsIgnoreCase("ORDER")) {
                if (!payload.has("currency")) {
                    errors.add("SAP orders must include currency code");
                }
            }

        } catch (Exception e) {
            errors.add("Invalid JSON payload: " + e.getMessage());
        }

        boolean valid = errors.isEmpty();
        log.info("[VALIDATION-TOOL] Result: valid={}, errors={}, warnings={}", valid, errors.size(), warnings.size());

        return """
                {
                  "valid": %s,
                  "errors": %s,
                  "warnings": %s
                }
                """.formatted(valid, toJsonArray(errors), toJsonArray(warnings));
    }

    @Tool("Detect field-level conflicts between incoming data and the current Salesforce record. Returns a conflict report.")
    public String detectConflicts(String currentSfRecordJson, String incomingPayloadJson) {
        log.info("[VALIDATION-TOOL] Detecting conflicts between incoming payload and SF record");

        List<String> conflicts = new ArrayList<>();
        String severity = "NONE";

        try {
            JsonNode current = objectMapper.readTree(currentSfRecordJson);
            JsonNode incoming = objectMapper.readTree(incomingPayloadJson);

            if (!current.has("found") || !current.get("found").asBoolean()) {
                return "{\"hasConflicts\": false, \"conflicts\": [], \"severity\": \"NONE\", \"note\": \"No existing SF record — clean insert\"}";
            }

            // Check price conflict
            if (current.has("price") && incoming.has("price")) {
                double currentPrice = current.get("price").asDouble();
                double incomingPrice = incoming.get("price").asDouble();
                double diff = Math.abs(currentPrice - incomingPrice);
                if (diff > 0) {
                    conflicts.add("PRICE_MISMATCH: SF=$" + currentPrice + " vs incoming=$" + incomingPrice + " (diff=$" + diff + ")");
                    severity = diff > 1000 ? "CRITICAL" : diff > 100 ? "HIGH" : "MEDIUM";
                }
            }

            // Check status conflict
            if (current.has("status") && incoming.has("status")) {
                String currentStatus = current.get("status").asText();
                String incomingStatus = incoming.get("status").asText();
                if (!currentStatus.equalsIgnoreCase(incomingStatus)) {
                    conflicts.add("STATUS_CONFLICT: SF=" + currentStatus + " vs incoming=" + incomingStatus);
                    if ("Active".equalsIgnoreCase(currentStatus) && "Cancelled".equalsIgnoreCase(incomingStatus)) {
                        severity = "CRITICAL";
                    } else if (severity.equals("NONE")) {
                        severity = "MEDIUM";
                    }
                }
            }

            // Check timestamp (stale update detection)
            if (current.has("lastModifiedAt") && incoming.has("timestamp")) {
                String sfTimestamp = current.get("lastModifiedAt").asText();
                String incomingTimestamp = incoming.get("timestamp").asText();
                if (incomingTimestamp.compareTo(sfTimestamp) < 0) {
                    conflicts.add("STALE_UPDATE: Incoming timestamp " + incomingTimestamp + " is older than SF record " + sfTimestamp);
                    if (severity.equals("NONE")) severity = "LOW";
                }
            }

            // Duplicate email check for leads
            if (current.has("email") && incoming.has("email")) {
                String currentEmail = current.get("email").asText();
                String incomingEmail = incoming.get("email").asText();
                if (currentEmail.equalsIgnoreCase(incomingEmail) && current.has("found") && current.get("found").asBoolean()) {
                    conflicts.add("DUPLICATE_DETECTED: Lead with email " + currentEmail + " already exists in Salesforce");
                    if (severity.equals("NONE")) severity = "HIGH";
                }
            }

        } catch (Exception e) {
            conflicts.add("Error during conflict detection: " + e.getMessage());
            severity = "HIGH";
        }

        boolean hasConflicts = !conflicts.isEmpty();
        log.info("[VALIDATION-TOOL] Conflicts found: {}, severity: {}", conflicts.size(), severity);

        return """
                {
                  "hasConflicts": %s,
                  "conflictCount": %d,
                  "severity": "%s",
                  "conflicts": %s
                }
                """.formatted(hasConflicts, conflicts.size(), severity, toJsonArray(conflicts));
    }

    // ── Entity Validators ────────────────────────────────────────────────────

    private void validateLead(JsonNode payload, List<String> errors, List<String> warnings) {
        if (!payload.has("email") && !payload.has("phone")) {
            errors.add("Lead must have at least email or phone");
        }
        if (!payload.has("firstName") || !payload.has("lastName")) {
            errors.add("Lead must have firstName and lastName");
        }
        if (!payload.has("vehicleInterest")) {
            warnings.add("Lead missing vehicleInterest — will affect lead scoring");
        }
    }

    private void validateOrder(JsonNode payload, List<String> errors, List<String> warnings) {
        if (!payload.has("customerId")) errors.add("Order missing required field: customerId");
        if (!payload.has("vehicleModel")) errors.add("Order missing required field: vehicleModel");
        if (!payload.has("price")) errors.add("Order missing required field: price");
        if (payload.has("price") && payload.get("price").asDouble() <= 0) {
            errors.add("Order price must be greater than 0");
        }
    }

    private void validateInvoice(JsonNode payload, List<String> errors, List<String> warnings) {
        if (!payload.has("orderId")) errors.add("Invoice missing required field: orderId");
        if (!payload.has("amount")) errors.add("Invoice missing required field: amount");
        if (!payload.has("currency")) errors.add("Invoice missing required field: currency");
    }

    private void validateSubscription(JsonNode payload, List<String> errors, List<String> warnings) {
        if (!payload.has("customerId")) errors.add("Subscription missing required field: customerId");
        if (!payload.has("plan")) errors.add("Subscription missing required field: plan");
        if (!payload.has("status")) errors.add("Subscription missing required field: status");
    }

    private void validateVehicleConfig(JsonNode payload, List<String> errors, List<String> warnings) {
        if (!payload.has("model")) errors.add("VehicleConfig missing required field: model");
        if (!payload.has("basePrice")) errors.add("VehicleConfig missing required field: basePrice");
        if (!payload.has("configSessionId")) warnings.add("Missing configSessionId — cannot detect stale session");
    }

    private String toJsonArray(List<String> items) {
        if (items.isEmpty()) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < items.size(); i++) {
            sb.append("\"").append(items.get(i).replace("\"", "'")).append("\"");
            if (i < items.size() - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }
}
