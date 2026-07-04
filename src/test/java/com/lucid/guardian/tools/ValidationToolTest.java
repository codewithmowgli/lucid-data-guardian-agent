package com.lucid.guardian.tools;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ValidationToolTest {

    private ValidationTool validationTool;

    @BeforeEach
    void setUp() {
        validationTool = new ValidationTool();
    }

    @Test
    @DisplayName("Valid LEAD payload passes validation")
    void validLeadPayloadPassesValidation() {
        String payload = """
                {
                  "entityId": "LEAD-001",
                  "timestamp": "2025-06-01T10:00:00Z",
                  "email": "john@example.com",
                  "firstName": "John",
                  "lastName": "Smith",
                  "vehicleInterest": "Lucid Air Grand Touring"
                }
                """;

        String result = validationTool.validatePayload("PARTNER_PORTAL", "LEAD", payload);
        assertThat(result).contains("\"valid\": true");
        assertThat(result).contains("\"errors\": []");
    }

    @Test
    @DisplayName("LEAD missing email and phone fails validation")
    void leadMissingContactFailsValidation() {
        String payload = """
                {
                  "entityId": "LEAD-002",
                  "timestamp": "2025-06-01T10:00:00Z",
                  "firstName": "Jane",
                  "lastName": "Doe"
                }
                """;

        String result = validationTool.validatePayload("PARTNER_PORTAL", "LEAD", payload);
        assertThat(result).contains("\"valid\": false");
        assertThat(result).contains("email or phone");
    }

    @Test
    @DisplayName("Valid ORDER payload passes validation")
    void validOrderPayloadPassesValidation() {
        String payload = """
                {
                  "entityId": "ORDER-001",
                  "timestamp": "2025-06-01T10:00:00Z",
                  "customerId": "CUST-001",
                  "vehicleModel": "Lucid Air Pure",
                  "price": 69900,
                  "currency": "USD"
                }
                """;

        String result = validationTool.validatePayload("PARTNER_PORTAL", "ORDER", payload);
        assertThat(result).contains("\"valid\": true");
    }

    @Test
    @DisplayName("ORDER with price zero fails validation")
    void orderWithZeroPriceFailsValidation() {
        String payload = """
                {
                  "entityId": "ORDER-002",
                  "timestamp": "2025-06-01T10:00:00Z",
                  "customerId": "CUST-001",
                  "vehicleModel": "Lucid Air Pure",
                  "price": 0
                }
                """;

        String result = validationTool.validatePayload("SAP", "ORDER", payload);
        assertThat(result).contains("\"valid\": false");
    }

    @Test
    @DisplayName("Price conflict detected between SF and incoming payload")
    void priceConflictDetected() {
        String sfRecord = """
                {
                  "found": true,
                  "price": 92500,
                  "status": "Confirmed",
                  "lastModifiedAt": "2025-06-01T10:00:00Z"
                }
                """;

        String incoming = """
                {
                  "entityId": "ORDER-001",
                  "price": 89900,
                  "timestamp": "2025-06-02T10:00:00Z"
                }
                """;

        String result = validationTool.detectConflicts(sfRecord, incoming);
        assertThat(result).contains("\"hasConflicts\": true");
        assertThat(result).contains("PRICE_MISMATCH");
    }

    @Test
    @DisplayName("Stale update detected when incoming timestamp is older than SF record")
    void staleUpdateDetected() {
        String sfRecord = """
                {
                  "found": true,
                  "status": "Active",
                  "lastModifiedAt": "2025-06-20T10:00:00Z"
                }
                """;

        String incoming = """
                {
                  "entityId": "CONFIG-001",
                  "model": "Lucid Air",
                  "timestamp": "2025-06-01T08:00:00Z"
                }
                """;

        String result = validationTool.detectConflicts(sfRecord, incoming);
        assertThat(result).contains("STALE_UPDATE");
    }

    @Test
    @DisplayName("No conflict when SF record does not exist")
    void noConflictWhenSfRecordNotFound() {
        String sfRecord = "{\"found\": false, \"message\": \"No record found\"}";
        String incoming = """
                {
                  "entityId": "LEAD-NEW-001",
                  "email": "new@example.com",
                  "timestamp": "2025-06-01T10:00:00Z"
                }
                """;

        String result = validationTool.detectConflicts(sfRecord, incoming);
        assertThat(result).contains("\"hasConflicts\": false");
        assertThat(result).contains("clean insert");
    }

    @Test
    @DisplayName("Duplicate lead detected when same email exists in SF")
    void duplicateLeadDetected() {
        String sfRecord = """
                {
                  "found": true,
                  "email": "customer@example.com",
                  "status": "Open",
                  "lastModifiedAt": "2025-06-01T10:00:00Z"
                }
                """;

        String incoming = """
                {
                  "entityId": "LEAD-003",
                  "email": "customer@example.com",
                  "timestamp": "2025-06-02T10:00:00Z"
                }
                """;

        String result = validationTool.detectConflicts(sfRecord, incoming);
        assertThat(result).contains("DUPLICATE_DETECTED");
    }
}
