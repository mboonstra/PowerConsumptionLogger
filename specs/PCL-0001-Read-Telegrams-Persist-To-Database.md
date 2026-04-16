# Read Telegrams & Persist to DB - Implementation Spec

> **Jira Tracking**: N/A  
> **Epic**: N/A - MVP  
> **Status**: ![Complete](https://img.shields.io/badge/status-complete-green)  
> <!-- Status options: draft | in-review | approved | implementing | complete -->

**Business Context**: Initial "release" of the PowerConsumptionLogger. Reads telegrams by subscribing to MQTT topics 
and persists these telegrams in a database (H2 for local development). This allows me to read this data at a later time,
allowing me to get insights into my power consumption.

---

## 1. Executive Summary

Having gotten a smart electricity meter reader I've been gathering data over the past year that gives me some limited
insights into my energy consumption. Storing the telegrams (status updates usually sent every 10 seconds) allows me to
process this data in a more comprehensive way.

This feature enables persistent storage of DSMR smart meter data. The application subscribes to MQTT topics published
by the meter reader, aggregates partial messages into complete Telegram objects, and persists them to a database for
later analysis and reporting.

**Completed**: The application successfully stores telegrams to H2 (development) or PostgreSQL (production) databases.

---

## 2. Current State Analysis

### Existing Code Locations

| File                                    | Purpose                                                                    | Status   |
|-----------------------------------------|----------------------------------------------------------------------------|----------|
| `domain/process/TelegramService.java`   | Process telegrams and trigger persistence                                  | Complete |
| `mqtt/TelegramAggregator.java`          | Combine telegram data from MQTT topics, then emit a single filled Telegram | Complete |
| `mqtt/PowerConsumptionMessageHandler.java` | Handle incoming MQTT messages                                           | Complete |
| `database/TelegramPersistenceAdapter.java` | Persistence port implementation                                          | Complete |

### Data Models

| Model             | Location                             | Purpose                        |
|-------------------|--------------------------------------|--------------------------------|
| `Telegram`        | `domain/model/Telegram.java`         | Domain model for telegram data |
| `TelegramEntity`  | `database/model/TelegramEntity.java` | JPA entity for persistence     |

### Pain Points

No pain points have been identified at this time.

---

## 3. Requirements

### Functional Requirements

<!-- Use FR-X numbering for traceability -->

| ID      | Requirement                                                                    | Priority |
|---------|--------------------------------------------------------------------------------|----------|
| FR-0001 | Subscribe to configured MQTT topics for DSMR telegram data                     | P0       |
| FR-0002 | Aggregate partial messages from multiple topics into a complete Telegram object | P0       |
| FR-0003 | Persist each complete Telegram to the database                                 | P0       |
| FR-0004 | Handle missing or malformed topic data gracefully                              | P1       |

### Non-Functional Requirements

<!-- Performance, security, accessibility, etc. -->

| ID       | Requirement                                                        | Priority |
|----------|--------------------------------------------------------------------|----------|
| NFR-0001 | Process telegrams within 1 second of receipt                       | P1       |
| NFR-0002 | Support configurable database (H2 for dev, PostgreSQL for prod)    | P0       |

---

## 4. Technical Design

### Architecture Diagram

<!-- ASCII art or Mermaid diagram showing component relationships -->

The architecture of this application should adhere to the Hexagonal architecture, also known as ports and adapters. On 
the driving side (inbound) we will not require interfaces, whilst on the driven (outbound) side we will require an 
interface to enforce loose coupling and the portability of domain processes.
```
                        |-----------------|     |-----------------|     |-----------------|
                        |  Domain Process |---->| Persistence-    |---->| Telegram-       |
                        |    (domain)     |     | -Adapter (outb.)|     |   -Repository   |
                        |-----------------|     |-----------------|     |-----------------|
                                 ^
                                 |
|-----------------|     |-----------------|
|  MQTT Messages  |---->|  Driving side   |
|    (inbound)    |     |   (inbound)     |
|-----------------|     |-----------------|
```

### Types & Data Models

<!-- New interfaces/types for this feature -->

| Class            | Location                             | Purpose                          |
|------------------|--------------------------------------|----------------------------------|
| `Telegram`       | `domain/model/Telegram.java`         | Domain model for telegram data   |
| `TelegramEntity` | `database/model/TelegramEntity.java` | JPA entity for persistence       |

### API Contracts

<!-- Document new or modified API endpoints -->

N/A

### State Management

<!-- Frontend state structure, if applicable -->

N/A

### Event Contracts

<!-- Real-time event structures, if applicable -->

**Channel/Topic**: `DSMR-API/#`

---

## 5. UI/UX Design

### Wireframes / Mockups

N/A

### State Transitions

<!-- User flow and UI states -->

N/A

### Error States

N/A

---

## 6. Testing Strategy

### Test Pyramid

| Layer       | Coverage Target  | Focus Areas                                |
|-------------|------------------|--------------------------------------------|
| Unit        | 80%              | Domain services, utilities, pure functions |
| Integration | 80%              | Store actions, API adapters, hooks         |
| E2E         | N/A              | N/A                                        |

### Unit Test Scenarios

<!-- Specific test cases for domain logic -->

Left up to dev discretion, as long as coverage is met.

### Integration Test Scenarios

Left up to dev discretion, as long as coverage is met.

### E2E Test Scenarios

N/A

### Manual Test Scenarios

<!-- Tests that require human judgment or are impractical to automate -->
N/A

### Edge Cases & Truth Tables

<!-- Document complex conditional logic -->

N/A

---

## 7. Implementation Phases

> This is just an example of potential phases, not a hard requirement.

<!-- Break down into reviewable PR chunks. Each phase = 1 PR -->

### Phase 1: MQTT Integration

**Estimated PR Size**: M

- [x] Add Spring Integration MQTT dependency
- [x] Configure MQTT client connection properties
- [x] Create `MqttConfig` to set up message channel and adapter
- [x] Subscribe to DSMR-API topics

**Exit Criteria**: Application connects to MQTT broker and receives messages from configured topics

### Phase 2: Creating Telegram Objects

**Estimated PR Size**: M

- [x] Create `Telegram` domain model with all DSMR fields
- [x] Create `TelegramAggregator` to collect partial messages from multiple topics
- [x] Implement `PowerConsumptionMessageHandler` to process incoming MQTT messages
- [x] Aggregate partial data into complete `Telegram` objects

**Exit Criteria**: Complete `Telegram` objects are created from incoming MQTT topic data

### Phase 3: Persist Telegram Objects

**Estimated PR Size**: M

- [x] Create `TelegramEntity` JPA entity
- [x] Create `TelegramRepository` for database operations
- [x] Implement `TelegramPersistenceAdapter` (driven port)
- [x] Create `TelegramPersistencePort` interface
- [x] Wire `TelegramService` to persist complete telegrams
- [x] Create domain-to-entity and entity-to-domain mappers

**Exit Criteria**: Telegram objects are persisted to the database upon completion

---

## 8. Observability & SLOs

> Define how this feature will be measured, monitored, and when it's considered "healthy."

### Service Level Indicators (SLIs)

N/A - No monitoring infrastructure in place

### Service Level Objectives (SLOs)

N/A - No monitoring infrastructure in place

### Error Budget

N/A - No monitoring infrastructure in place

### Monitoring & Alerting

#### Dashboards

N/A - No monitoring infrastructure in place

#### Alerts

N/A - No monitoring infrastructure in place

#### Logging Requirements

| Log Event           | Level | Required Fields                           | Purpose         |
|---------------------|-------|-------------------------------------------|-----------------|
| Request received    | INFO  | `request_id`, `user_id`, `endpoint`       | Tracing         |
| Operation completed | INFO  | `request_id`, `duration_ms`, `status`     | SLI measurement |
| Error occurred      | ERROR | `request_id`, `error_type`, `stack_trace` | Debugging       |
| Business event      | INFO  | `event_type`, `entity_id`, `metadata`     | Audit trail     |

### Validation Checklist

- [ ] Logging includes all required fields

---

## 9. Rollback & Incident Response

> **MANDATORY SECTION** - All features require documented rollback procedures.

### Feature Flag

N/A

### Rollback Procedure

N/A - This describes the initial version of this project; there is nothing to roll back to.

### Incident Indicators

N/A

### Communication Plan

N/A

### Data Cleanup (if applicable)

- [x] No data migration required

---

## 10. Open Questions

### For Product

N/A

### For Engineering

N/A

### For QA

N/A

### For UI/UX

N/A

---

## 11. Dependencies

### Internal Dependencies

N/A

### External Dependencies

| Service               | Purpose                        | Documentation |
|-----------------------|--------------------------------|---------------|
| MQTT Broker (Mosquitto) | Receives DSMR telegram data  | —             |
| PostgreSQL            | Persistent storage (production) | —             |
| H2 Database           | Persistent storage (development) | —             |

---

## 12. Risks & Mitigations

| Risk                              | Probability | Impact | Mitigation                                          |
|-----------------------------------|-------------|--------|-----------------------------------------------------|
| MQTT broker unavailable           | Low         | High   | Application retries connection automatically        |
| Database disk full                | Low         | High   | Monitor storage; telegrams are small (~1KB each)    |
| Message loss during aggregation   | Low         | Medium | Telegrams arrive every ~10s; missing one is acceptable |

---

## 13. Acceptance Criteria

<!-- Checkboxes for Product/QA sign-off -->

### Functional

- [x] Application connects to configured MQTT broker
- [x] Application subscribes to configured DSMR topics
- [x] Complete Telegram objects are created from partial MQTT messages
- [x] Telegrams are persisted to the database

### Performance

- [x] Telegrams are processed within 1 second of receipt

### Accessibility

N/A (backend service)

### Security

N/A (internal service, no authentication required)

---

## 14. References

### Related Specs

N/A

### Existing Implementation Files

| File | Purpose |
|------|---------|
| `domain/model/Telegram.java` | Domain model |
| `database/model/TelegramEntity.java` | JPA entity |
| `database/repository/TelegramRepository.java` | Database operations |
| `database/TelegramPersistenceAdapter.java` | Persistence port implementation |
| `mqtt/TelegramAggregator.java` | Combines partial MQTT messages |
| `mqtt/PowerConsumptionMessageHandler.java` | Handles incoming MQTT messages |
| `domain/process/TelegramService.java` | Domain service |
| `config/MqttConfig.java` | MQTT configuration |

### Documentation

- `specs/posted_subtopics.md` — MQTT topic definitions and example payloads
- `specs/telegrams_and_timed_consumption.md` — Explanation of Telegram and TimedPowerConsumption concepts

---

## 15. Implementation Focus

> **For implementers (human or AI)**: Start here. This section consolidates everything needed to build the feature without wading through review-focused content.

### Quick Context

A Spring Boot application that subscribes to MQTT topics containing DSMR smart meter data, aggregates partial messages into complete Telegram objects, and persists them to a database for later analysis.

### What to Build

**Status: COMPLETE**

**Phase 1: MQTT Integration**
- [x] Add Spring Integration MQTT dependency
- [x] Configure MQTT client connection properties
- [x] Create `MqttConfig` to set up message channel and adapter
- [x] Subscribe to DSMR-API topics

**Phase 2: Creating Telegram Objects**
- [x] Create `Telegram` domain model with all DSMR fields
- [x] Create `TelegramAggregator` to collect partial messages from multiple topics
- [x] Implement `PowerConsumptionMessageHandler` to process incoming MQTT messages
- [x] Aggregate partial data into complete `Telegram` objects

**Phase 3: Persist Telegram Objects**
- [x] Create `TelegramEntity` JPA entity
- [x] Create `TelegramRepository` for database operations
- [x] Implement `TelegramPersistenceAdapter` (driven port)
- [x] Create `TelegramPersistencePort` interface
- [x] Wire `TelegramService` to persist complete telegrams
- [x] Create domain-to-entity and entity-to-domain mappers

### Contracts to Follow

**Types/Interfaces**: See §4 Technical Design → Types & Data Models

- `Telegram` — Domain model representing a complete DSMR telegram
- `TelegramEntity` — JPA entity for database persistence

**API Endpoints**: N/A (no REST API in this service)

**Events**: MQTT subscription to `DSMR-API/#` topics

### Tests to Write

**Unit Tests** (target: 80%):
- Left up to dev discretion, as long as coverage is met

**Integration Tests** (target: 80%):
- Left up to dev discretion, as long as coverage is met

**E2E Tests**: N/A

### Definition of Done

- [x] All implementation phases complete
- [x] Application connects to configured MQTT broker
- [x] Application subscribes to configured DSMR topics
- [x] Complete Telegram objects are created from partial MQTT messages
- [x] Telegrams are persisted to the database
- [x] Telegrams are processed within 1 second of receipt

### AI Assistant Notes

**Patterns to follow**:
- Hexagonal architecture (ports and adapters)
- Domain models separate from JPA entities
- MapStruct for entity/domain mapping

**Common pitfalls**:
- MQTT messages arrive on separate topics; must aggregate before persisting
- Telegrams arrive every ~10 seconds; handle missing messages gracefully

**Key constraints**:
- Process telegrams within 1 second of receipt
- Support H2 (dev) and PostgreSQL (prod) databases

---

## Appendices

N/A

---

<!--
REVIEWER CHECKLIST (for spec PR reviews):

Product Review:
- [ ] Requirements accurately capture user needs
- [ ] Acceptance criteria are testable
- [ ] Edge cases are addressed

UI/UX Review:
- [ ] Wireframes/mockups provided
- [ ] Error states documented
- [ ] Accessibility considered

QA Review:
- [ ] Test strategy covers critical paths
- [ ] Edge cases documented
- [ ] Coverage targets appropriate
- [ ] Manual test scenarios identified where automation impractical
- [ ] Test data requirements defined

Engineering Review:
- [ ] Architecture follows project patterns
- [ ] API contracts are complete
- [ ] State management approach is sound
- [ ] Concurrency considerations addressed
- [ ] Rollback procedure is valid
- [ ] Implementation phases are appropriately sized

SRE/Observability Review:
- [ ] SLIs are measurable and meaningful
- [ ] SLO targets are realistic and aligned with business needs
- [ ] Error budget policy is defined
- [ ] Alerts are actionable (not noisy)
- [ ] Dashboards support drill-down to isolate issues (by endpoint, user, time range)
- [ ] Logging includes correlation IDs for tracing
-->
