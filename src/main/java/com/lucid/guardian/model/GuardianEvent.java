package com.lucid.guardian.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GuardianEvent(
        @NotBlank String eventId,
        @NotBlank String sourceSystem,   // PARTNER_PORTAL, LUCID_COM, SUBSCRIPTION_APP, LUCID_FINANCE, SAP
        @NotBlank String entityType,     // LEAD, ORDER, INVOICE, VEHICLE_CONFIG, SUBSCRIPTION
        @NotBlank String entityId,
        @NotBlank String action,         // UPSERT, DELETE
        @NotBlank String payloadJson,
        String timestamp
) {}
