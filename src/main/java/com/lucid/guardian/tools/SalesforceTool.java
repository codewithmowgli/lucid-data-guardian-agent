package com.lucid.guardian.tools;

import dev.langchain4j.agent.tool.Tool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SalesforceTool {

    private static final Logger log = LoggerFactory.getLogger(SalesforceTool.class);

    @Tool("Fetch the current record from Salesforce by object type and entity ID. Returns the current SF state as JSON.")
    public String fetchSalesforceRecord(String objectType, String entityId) {
        log.info("[SF-TOOL] Fetching SF record: type={}, id={}", objectType, entityId);

        // Mock Salesforce responses simulating real SF data
        return switch (objectType.toUpperCase()) {
            case "LEAD" -> mockLeadRecord(entityId);
            case "ORDER" -> mockOrderRecord(entityId);
            case "INVOICE" -> mockInvoiceRecord(entityId);
            case "SUBSCRIPTION" -> mockSubscriptionRecord(entityId);
            case "VEHICLE_CONFIG" -> mockVehicleConfigRecord(entityId);
            default -> "{\"found\": false, \"message\": \"No record found for " + objectType + " / " + entityId + "\"}";
        };
    }

    @Tool("Sync an approved record to Salesforce via upsert. Returns the Salesforce record ID on success.")
    public String syncToSalesforce(String objectType, String entityId, String payloadJson) {
        log.info("[SF-TOOL] Syncing to Salesforce: type={}, id={}", objectType, entityId);
        String sfRecordId = "SF-" + objectType.substring(0, 3).toUpperCase() + "-" + System.currentTimeMillis();
        log.info("[SF-TOOL] Successfully synced. SF Record ID: {}", sfRecordId);
        return "{\"success\": true, \"sfRecordId\": \"" + sfRecordId + "\", \"message\": \"Record upserted successfully\"}";
    }

    // ── Mock SF Records ──────────────────────────────────────────────────────

    private String mockLeadRecord(String entityId) {
        if (entityId.contains("NEW")) {
            return "{\"found\": false, \"message\": \"No existing lead found\"}";
        }
        return """
                {
                  "found": true,
                  "sfRecordId": "LEAD-SF-001",
                  "email": "customer@example.com",
                  "firstName": "John",
                  "lastName": "Smith",
                  "vehicleInterest": "Lucid Air Grand Touring",
                  "status": "Open",
                  "createdAt": "2025-06-01T10:00:00Z",
                  "lastModifiedAt": "2025-06-15T14:30:00Z"
                }
                """;
    }

    private String mockOrderRecord(String entityId) {
        return """
                {
                  "found": true,
                  "sfRecordId": "ORDER-SF-001",
                  "orderId": "%s",
                  "vehicleModel": "Lucid Air Pure",
                  "price": 69900,
                  "currency": "USD",
                  "status": "Confirmed",
                  "customerId": "CUST-001",
                  "createdAt": "2025-05-20T09:00:00Z",
                  "lastModifiedAt": "2025-06-10T11:00:00Z"
                }
                """.formatted(entityId);
    }

    private String mockInvoiceRecord(String entityId) {
        return """
                {
                  "found": true,
                  "sfRecordId": "INV-SF-001",
                  "invoiceId": "%s",
                  "orderId": "ORDER-001",
                  "amount": 69900,
                  "currency": "USD",
                  "status": "Pending",
                  "createdAt": "2025-06-05T08:00:00Z"
                }
                """.formatted(entityId);
    }

    private String mockSubscriptionRecord(String entityId) {
        return """
                {
                  "found": true,
                  "sfRecordId": "SUB-SF-001",
                  "subscriptionId": "%s",
                  "customerId": "CUST-002",
                  "plan": "Lucid Care Plus",
                  "status": "Active",
                  "renewalDate": "2026-01-01",
                  "lastModifiedAt": "2025-06-01T10:00:00Z"
                }
                """.formatted(entityId);
    }

    private String mockVehicleConfigRecord(String entityId) {
        return """
                {
                  "found": true,
                  "sfRecordId": "CONFIG-SF-001",
                  "configId": "%s",
                  "model": "Lucid Air Grand Touring",
                  "basePrice": 138000,
                  "color": "Stellar White",
                  "range": 516,
                  "lastPriceUpdate": "2025-06-20T00:00:00Z",
                  "lastModifiedAt": "2025-06-20T08:00:00Z"
                }
                """.formatted(entityId);
    }
}
