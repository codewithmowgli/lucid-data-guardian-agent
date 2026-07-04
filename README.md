# Lucid Data Guardian Agent

An agentic AI system that enforces Salesforce data integrity across Lucid Motors' multi-system ecosystem.

## Problem
5+ source systems (Partner Portal, Lucid.com, Subscription App, Lucid Finance, SAP) push data to Salesforce with zero intelligent validation — causing duplicate leads, price conflicts, stale updates, and SOX audit exposure.

## Solution
An AI agent intercepts every inbound Kafka event, runs a 7-step autonomous reasoning pipeline, and decides: **APPROVE / REJECT / QUARANTINE / ESCALATE_TO_HUMAN** — with a full LLM reasoning audit trail.

## Pipeline
```
INGEST → VALIDATE → CONFLICT_CHECK → DECISION (AI) → AUDIT → NOTIFY → SYNC
```

## Tech Stack
- Java 21, Spring Boot 3.3.5
- LangChain4j 0.35.0 + Ollama (llama3.1)
- Apache Kafka
- PostgreSQL (audit store)
- Docker Compose (local), AWS EKS (production)

## Run Locally

### Prerequisites
- Java 21
- Docker Desktop
- Ollama with llama3.1: `ollama pull llama3.1`

### Start infrastructure
```bash
docker-compose up -d
```

### Run the agent
```bash
./mvnw spring-boot:run
```

### API
Swagger UI: http://localhost:8080/swagger-ui.html

### Test with a sample event
```bash
curl -X POST http://localhost:8080/api/v1/guardian/process \
  -H "Content-Type: application/json" \
  -d '{
    "eventId": "EVT-001",
    "sourceSystem": "PARTNER_PORTAL",
    "entityType": "LEAD",
    "entityId": "LEAD-NEW-001",
    "action": "UPSERT",
    "payloadJson": "{\"entityId\":\"LEAD-NEW-001\",\"email\":\"john@example.com\",\"firstName\":\"John\",\"lastName\":\"Smith\",\"vehicleInterest\":\"Lucid Air Grand Touring\",\"timestamp\":\"2025-06-01T10:00:00Z\"}",
    "timestamp": "2025-06-01T10:00:00Z"
  }'
```

## Author
Dilip Agnihotri — github.com/codewithmowgli
