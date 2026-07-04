package com.lucid.guardian.tools;

import dev.langchain4j.agent.tool.Tool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class NotificationTool {

    private static final Logger log = LoggerFactory.getLogger(NotificationTool.class);

    @Tool("Send a notification to the appropriate channel (Slack or email) based on severity. Use for REJECT, QUARANTINE, and ESCALATE decisions.")
    public String sendNotification(String channel, String severity, String message) {
        log.warn("[NOTIFICATION-TOOL] [{}] [{}] {}", severity, channel, message);

        // In production: integrate with Slack webhook or SNS
        // For local dev: logs act as notification channel
        String logMessage = switch (severity.toUpperCase()) {
            case "CRITICAL" -> "🚨 CRITICAL ALERT on #" + channel + ": " + message;
            case "HIGH"     -> "⚠️  HIGH ALERT on #" + channel + ": " + message;
            case "WARNING"  -> "⚠️  WARNING on #" + channel + ": " + message;
            default         -> "ℹ️  INFO on #" + channel + ": " + message;
        };

        log.warn("[SLACK-MOCK] {}", logMessage);
        return "{\"sent\": true, \"channel\": \"" + channel + "\", \"severity\": \"" + severity + "\"}";
    }

    @Tool("Escalate a critical data conflict to a human data steward by creating a Jira ticket and sending a direct Slack message.")
    public String escalateToHuman(String issueTitle, String description, String assignee) {
        log.error("[NOTIFICATION-TOOL] 🚨 ESCALATING TO HUMAN: {}", issueTitle);
        log.error("[NOTIFICATION-TOOL] Assignee: {}", assignee);
        log.error("[NOTIFICATION-TOOL] Description: {}", description);

        // In production: POST to Jira REST API + Slack DM
        String jiraTicketId = "DATA-" + System.currentTimeMillis() % 10000;

        log.error("[JIRA-MOCK] Created ticket {} assigned to {} — {}", jiraTicketId, assignee, issueTitle);

        return """
                {
                  "escalated": true,
                  "jiraTicketId": "%s",
                  "assignee": "%s",
                  "message": "Human escalation created. Data steward notified via Slack and Jira."
                }
                """.formatted(jiraTicketId, assignee);
    }
}
