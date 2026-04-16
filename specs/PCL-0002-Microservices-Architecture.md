# Microservices Architecture - Implementation Spec

> **Jira Tracking**: N/A  
> **Epic**: N/A - MVP  
> **Status**: ![Implementing](https://img.shields.io/badge/status-implementing-orange)
> <!-- Status options: draft | in-review | approved | implementing | complete -->

**Business Context**: Refactor the PowerConsumptionLogger into a microservices architecture to support additional functionality: scheduled aggregation of power consumption data into configurable time windows, and a query API for retrieving and calculating TimedEnergyConsumption data.

---

## 1. Executive Summary

The current PowerConsumptionLogger monolith handles MQTT ingestion and telegram persistence. To support new requirements around power consumption aggregation and querying, we're splitting functionality into dedicated microservices.

This architecture enables:
- **Configurable aggregation intervals** — Different deployments can calculate 1min, 5min, 15min, or 1hr aggregations
- **Separation of concerns** — Each service has a single responsibility
- **Independent scaling** — Services can be scaled based on their specific load patterns
- **Shared database** — Services share PostgreSQL but are confined to their own tables

---

## 2. Current State Analysis

### Existing Code Locations

| File                                       | Purpose                   | Action                                      |
|--------------------------------------------|---------------------------|---------------------------------------------|
| `power-consumption-logger/` (entire app)   | MQTT ingest + HTTP POST   | ✅ Modified to POST telegrams to TelegramService |
| `common-models/` (shared DTOs)             | Inter-service DTOs        | ✅ Created                                  |
| `telegram-service/` (new service)          | Telegram storage REST API | ✅ Created                                  |

### Data Models

| Model                            | Location                  | Purpose                           |
|----------------------------------|---------------------------|-----------------------------------|
| `Telegram` (domain)              | power-consumption-logger  | Internal domain model             |
| `Telegram` (domain)              | telegram-service          | Internal domain model             |
| `TimedPowerConsumption` (domain) | power-consumption-logger  | Internal domain model             |
| `TelegramResponse` (DTO)         | common-models             | Inter-service communication       |
| `TimedEnergyConsumptionResponse` | common-models             | Inter-service communication       |
| `TimeRangeRequest`               | common-models             | Time range query requests         |

### Pain Points

- Monolithic design limits flexibility for different aggregation configurations per deployment
- No REST API for querying stored data
- Aggregation logic tightly coupled to ingestion

---

## 3. Requirements

### Functional Requirements

| ID      | Requirement                                                                        | Priority |
|---------|------------------------------------------------------------------------------------|----------|
| FR-0001 | TelegramService exposes POST endpoint for storing telegrams                        | P0       |
| FR-0002 | TelegramService exposes GET endpoint for retrieving telegrams by time range        | P0       |
| FR-0003 | EnergyMetricsService exposes POST endpoint to calculate and persist aggregations   | P0       |
| FR-0004 | EnergyMetricsService exposes GET endpoint to retrieve stored aggregations          | P0       |
| FR-0005 | EnergyMetricsService exposes GET endpoint to calculate on-demand (without storing) | P1       |
| FR-0006 | AggregationScheduler triggers aggregation at configurable intervals                | P0       |
| FR-0007 | PowerConsumptionLogger sends telegrams to TelegramService via HTTP POST            | P0       |
| FR-0008 | AggregationScheduler delays calculation until telegrams exist after window end     | P0       |
| FR-0009 | AggregationScheduler catches up on missed windows after service restart            | P0       |
| FR-0010 | AggregationScheduler backs off and retries if data not yet available               | P0       |

### Non-Functional Requirements

| ID       | Requirement                                                              | Priority |
|----------|--------------------------------------------------------------------------|----------|
| NFR-0001 | Services must start within 5 minutes on resource-constrained k3s cluster | P0       |
| NFR-0002 | Shared models distributed via common Maven module                        | P0       |
| NFR-0003 | Each service confined to its own database tables                         | P1       |

---

## 4. Technical Design

### Architecture Diagram

```
┌──────────────────────────┐
│  PowerConsumptionLogger  │  (MQTT ingest)
│  - Subscribes to MQTT    │
│  - Aggregates messages   │
└────────────┬─────────────┘
             │ POST /telegrams
             ▼
┌──────────────────────────┐
│     TelegramService      │  (owns: telegram table)
│  POST /telegrams         │
│  GET  /telegrams         │◄─────────────────────┐
└──────────────────────────┘                      │
             ▲                                    │
             │ GET /telegrams                     │ GET /telegrams
             │                                    │ (check data readiness)
┌───────────────────────────────────────────────────┐
│               EnergyMetricsService                │  (owns: timed_energy_consumption table)
│  GET  /timed-energy-consumption  (retrieve/calc)  │
│  POST /timed-energy-consumption  (calc & persist) │
└───────────────────────────────────────────────────┘
             ▲
             │ POST /timed-energy-consumption
             │
┌─────────────────────────────────────┐
│       AggregationScheduler          │
│  - Configurable durations           │
│  - Clock-aligned windows            │
│  - Delayed trigger (30s default)    │
│  - Data readiness check             │
│  - Back-off & retry on failure      │
│  - Catch-up on startup              │
└─────────────────────────────────────┘

┌──────────────────────────┐
│      common-models       │  (shared Maven module)
│  - TelegramResponse      │
│  - TimedEnergyConsumption│
│  - Request/Response DTOs │
└──────────────────────────┘
```

### Types & Data Models

**common-models module:**

| Class                            | Purpose                                                        |
|----------------------------------|----------------------------------------------------------------|
| `TelegramResponse`               | Response DTO for telegram data transfer between services       |
| `TimedEnergyConsumptionResponse` | Response DTO for aggregated consumption data                   |
| `TimeRangeRequest`               | Request object for time-based queries and aggregation requests |

### API Contracts

**TelegramService:**

| Method | Endpoint     | Purpose              | Request                    |
|--------|--------------|----------------------|----------------------------|
| POST   | `/telegrams` | Store a new telegram | Body: `TelegramResponse`   |
| GET    | `/telegrams` | Retrieve telegrams   | Query params: `from`, `to` |

**EnergyMetricsService:**

| Method | Endpoint                              | Purpose                          | Request                                |
|--------|---------------------------------------|----------------------------------|----------------------------------------|
| POST   | `/timed-energy-consumption`           | Calculate & persist              | Body: `TimeRangeRequest`               |
| GET    | `/timed-energy-consumption`           | Retrieve stored aggregations     | Query params: `from`, `to`, `interval` |
| POST   | `/timed-energy-consumption/calculate` | Calculate on-demand (no persist) | Body: `TimeRangeRequest`               |

### State Management

N/A (backend services)

### Event Contracts

**MQTT (PowerConsumptionLogger):**
- Channel/Topic: `DSMR-API/#`

**HTTP (inter-service):**
- TelegramService base URL: `http://telegram-service.default.svc:8080`
- EnergyMetricsService base URL: `http://energy-metrics-service.default.svc:8080`

---

## 5. UI/UX Design

N/A (backend services)

---

## 6. Testing Strategy

### Test Pyramid

| Layer       | Coverage Target | Focus Areas                                              |
|-------------|-----------------|----------------------------------------------------------|
| Unit        | 80%             | Domain services, calculations, mappers                   |
| Integration | 80%             | REST endpoints, database operations, inter-service calls |
| E2E         | N/A             | N/A                                                      |

### Unit Test Scenarios

Left up to dev discretion, as long as coverage is met.

### Integration Test Scenarios

Left up to dev discretion, as long as coverage is met.

### E2E Test Scenarios

N/A

### Manual Test Scenarios

N/A

### Edge Cases & Truth Tables

- Aggregation requests for time windows with no telegrams
- Overlapping aggregation intervals
- Missing telegrams within a time window (gaps in data)
- No telegram exists after window end (data not yet delivered)
- Service downtime causing multiple missed windows
- Telegram delivery delay exceeds triggerDelay setting

---

## 7. Implementation Phases

### Phase 1: Common Models Module ✅

**Estimated PR Size**: S

- [x] Create `common-models` Maven module
- [x] Move/create `TelegramDto` class
- [x] Move/create `TimedEnergyConsumptionDto` class
- [x] Create request/response DTOs
- [x] Configure module for use as dependency

**Exit Criteria**: common-models can be included as a dependency in other modules

### Phase 2: TelegramService ✅

**Estimated PR Size**: M

- [x] Create new Spring Boot application
- [x] Add common-models dependency
- [x] Create `TelegramEntity` and `TelegramRepository`
- [x] Implement POST `/telegrams` endpoint
- [x] Implement GET `/telegrams` endpoint (with time range filtering)
- [x] Create Dockerfile
- [x] Create Kubernetes manifests

**Exit Criteria**: TelegramService deployed to k3s, accepts POST and responds to GET requests

### Phase 3: Update PowerConsumptionLogger ✅

**Estimated PR Size**: S

- [x] Add common-models dependency
- [x] Remove local persistence logic
- [x] Add HTTP client to POST telegrams to TelegramService
- [x] Update configuration for TelegramService URL
- [ ] Rebuild and redeploy to k3s

**Exit Criteria**: PowerConsumptionLogger successfully sends telegrams to TelegramService

### Phase 4: EnergyMetricsService ✅

**Estimated PR Size**: L

- [x] Create new Spring Boot application
- [x] Add common-models dependency
- [x] Create `TimedEnergyConsumptionEntity` and repository
- [x] Implement aggregation calculation logic (see `specs/telegrams_and_timed_consumption.md`)
- [x] Add HTTP client to fetch telegrams from TelegramService
- [x] Implement POST `/timed-energy-consumption` endpoint (calculate & persist)
- [x] Implement GET `/timed-energy-consumption` endpoint (retrieve stored)
- [x] Implement POST `/timed-energy-consumption/calculate` endpoint (on-demand)
- [x] Create Dockerfile
- [x] Create Kubernetes manifests

**Exit Criteria**: EnergyMetricsService deployed, can calculate and store aggregations

### Phase 5: AggregationScheduler

**Estimated PR Size**: M

- [ ] Create new Spring Boot application
- [ ] Add common-models dependency
- [ ] Implement schedule configuration parsing (ISO 8601 durations)
- [ ] Implement clock-aligned window calculation
- [ ] Implement delayed trigger logic (configurable delay after window ends)
- [ ] Add HTTP client to query TelegramService for data readiness
- [ ] Implement back-off and retry when data not ready
- [ ] Add HTTP client to call EnergyMetricsService
- [ ] Implement catch-up logic on startup (query for missing windows)
- [ ] Create Dockerfile
- [ ] Create Kubernetes manifests

**Configuration format:**
```yaml
aggregation:
  schedules:
    - duration: PT1M    # 1-minute windows
    - duration: PT5M    # 5-minute windows
    - duration: PT15M   # 15-minute windows
    - duration: PT1H    # 1-hour windows

  # Timing settings
  triggerDelay: PT30S      # Wait 30s after window ends before attempting
  retryDelay: PT10S        # If data not ready, retry after 10s
  maxRetries: 6            # Give up after 6 retries

  # Catch-up settings
  catchUpOnStartup: true
  catchUpLimit: P7D        # Only catch up windows from last 7 days
```

**Scheduler logic:**
1. At each trigger time (window end + triggerDelay):
   - Calculate the window that just ended
   - Query TelegramService for a telegram after window end
   - If no telegram exists, schedule retry after retryDelay
   - If telegram exists, call EnergyMetricsService to calculate & persist
   - Log success/failure

2. On startup (if catchUpOnStartup=true):
   - Query EnergyMetricsService for existing windows
   - Identify gaps within catchUpLimit
   - Process gaps in chronological order (oldest first)
   - Same data readiness check applies

**Exit Criteria**: AggregationScheduler triggers EnergyMetricsService at configured intervals, handles delayed data, and catches up after downtime

---

## 8. Observability & SLOs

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

| Log Event             | Level | Required Fields                              | Purpose     |
|-----------------------|-------|----------------------------------------------|-------------|
| Telegram received     | INFO  | `telegram_id`, `timestamp`                   | Tracing     |
| Telegram stored       | INFO  | `telegram_id`, `service`                     | Audit       |
| Aggregation triggered | INFO  | `interval`, `time_window`                    | Tracing     |
| Aggregation completed | INFO  | `interval`, `duration_ms`, `records_created` | Performance |
| Error occurred        | ERROR | `service`, `error_type`, `stack_trace`       | Debugging   |

### Validation Checklist

- [ ] Logging includes all required fields

---

## 9. Rollback & Incident Response

### Feature Flag

N/A

### Rollback Procedure

**Per-service rollback:**
1. Redeploy previous container image version for affected service
2. Services are independently deployable; rollback does not affect other services

**Full rollback to monolith:**
1. Redeploy original PowerConsumptionLogger with local persistence
2. Update MQTT configuration to point to original service

### Incident Indicators

N/A

### Communication Plan

N/A

### Data Cleanup (if applicable)

- [ ] Database schema changes are additive (new tables for new services)
- [ ] Existing telegram table remains unchanged

---

## 10. Open Questions

### For Product

N/A

### For Engineering

- [x] Q: Should TelegramService and EnergyMetricsService share a database instance or have separate instances?
  - **Answer**: Share a database instance; each service confined to its own tables
- [x] Q: What retention policy should apply to stored TimedEnergyConsumption records?
  - **Answer**: Retain indefinitely; manual monitoring of database storage required

### For QA

N/A

### For UI/UX

N/A

---

## 11. Dependencies

### Internal Dependencies

| Module/Service         | Purpose                | Status                     |
|------------------------|------------------------|----------------------------|
| common-models          | Shared DTOs and models | Created                    |
| telegram-service       | Telegram storage API   | Created                    |
| PowerConsumptionLogger | MQTT ingestion         | Modified to use HTTP client |

### External Dependencies

| Service                 | Purpose                     | Documentation |
|-------------------------|-----------------------------|---------------|
| MQTT Broker (Mosquitto) | Receives DSMR telegram data | —             |
| PostgreSQL              | Shared persistent storage   | —             |
| k3s cluster             | Container orchestration     | —             |

---

## 12. Risks & Mitigations

| Risk                                            | Probability | Impact | Mitigation                                                  |
|-------------------------------------------------|-------------|--------|-------------------------------------------------------------|
| Inter-service communication failures            | Medium      | High   | Implement retry logic with exponential backoff              |
| Increased resource usage from multiple services | Medium      | Medium | Monitor resource usage; services are lightweight            |
| Data inconsistency between services             | Low         | High   | Services own their tables; clear boundaries                 |
| Scheduler misses aggregation window             | Low         | Low    | Automatic catch-up on startup; idempotent calculations      |
| Database storage exhaustion                     | Low         | High   | Manual monitoring of storage; records retained indefinitely |
| Telegram delivery delay exceeds trigger delay   | Low         | Medium | Configurable triggerDelay; back-off and retry logic         |

---

## 13. Acceptance Criteria

### Functional

- [x] PowerConsumptionLogger sends telegrams to TelegramService
- [x] TelegramService stores and retrieves telegrams via REST API
- [x] EnergyMetricsService calculates aggregations from telegram data
- [x] EnergyMetricsService persists and retrieves aggregations
- [ ] AggregationScheduler triggers aggregation at configured intervals
- [ ] AggregationScheduler waits for data readiness before calculating
- [ ] AggregationScheduler catches up on missed windows after restart
- [ ] Different deployments can have different aggregation intervals

### Performance

- [ ] All services start within 5 minutes on k3s cluster
- [ ] Aggregation calculation completes within 30 seconds for 1-hour window

### Accessibility

N/A (backend services)

### Security

N/A (internal services, no authentication required initially)

---

## 14. References

### Related Specs

- `specs/PCL-0001-Read-Telegrams-Persist-To-Database.md` — Original PowerConsumptionLogger spec

### Existing Implementation Files

| File                                                              | Purpose                            |
|-------------------------------------------------------------------|------------------------------------|
| `common-models/src/.../common/TelegramResponse.java`              | Shared DTO for telegram data       |
| `common-models/src/.../common/TimedEnergyConsumptionResponse.java`| Shared DTO for aggregated data     |
| `common-models/src/.../common/TimeRangeRequest.java`              | Shared DTO for time range queries  |
| `power-consumption-logger/src/.../domain/model/Telegram.java`     | Domain model in logger service     |
| `power-consumption-logger/src/.../domain/model/TimedPowerConsumption.java` | Domain model in logger service |
| `telegram-service/src/.../api/TelegramController.java`            | REST controller for telegram API   |
| `telegram-service/src/.../domain/service/TelegramDomainService.java` | Domain service implementing API port |
| `telegram-service/src/.../database/TelegramPersistenceAdapter.java` | Persistence adapter for telegrams |
| `telegram-service/Dockerfile`                                     | Container build for telegram-service |
| `telegram-service/k8s/deployment.yaml`                            | Kubernetes deployment manifest     |
| `telegram-service/k8s/service.yaml`                               | Kubernetes service manifest        |
| `power-consumption-logger/src/.../client/TelegramServiceHttpClient.java` | HTTP client for TelegramService |
| `power-consumption-logger/src/.../mapper/TelegramDomainToDtoMapper.java` | Mapper for domain to DTO        |

### Documentation

- `specs/posted_subtopics.md` — MQTT topic definitions and example payloads
- `specs/telegrams_and_timed_consumption.md` — Explanation of Telegram and TimedEnergyConsumption calculation logic

---

## 15. Implementation Focus

> **For implementers (human or AI)**: Start here. This section consolidates everything needed to build the feature.

### Quick Context

Refactor PowerConsumptionLogger into microservices: TelegramService (store/retrieve telegrams), EnergyMetricsService (calculate/store/retrieve aggregations), AggregationScheduler (trigger scheduled calculations), and a common-models shared Maven module.

### What to Build

**Phase 1: Common Models Module** ✅
- [x] Create `common-models` Maven module
- [x] Create shared DTOs

**Phase 2: TelegramService** ✅
- [x] Spring Boot app with REST endpoints for telegram CRUD
- [x] Dockerfile and k8s manifests

**Phase 3: Update PowerConsumptionLogger** ✅
- [x] Replace local persistence with HTTP POST to TelegramService

**Phase 4: EnergyMetricsService** ✅
- [x] Spring Boot app with aggregation calculation logic
- [x] REST endpoints for calculate/store/retrieve
- [x] Dockerfile and k8s manifests

**Phase 5: AggregationScheduler**
- [ ] Spring Boot app with scheduled triggers
- [ ] ISO 8601 duration-based configuration
- [ ] Clock-aligned window calculation
- [ ] Delayed trigger with data readiness check
- [ ] Back-off and retry logic
- [ ] Catch-up on startup
- [ ] Dockerfile and k8s manifests

### Contracts to Follow

**TelegramService API:**
- `POST /telegrams` — Store telegram (body: `TelegramResponse`)
- `GET /telegrams?from={datetime}&to={datetime}` — Retrieve by time range

**EnergyMetricsService API:**
- `POST /timed-energy-consumption` — Calculate & persist (body: `TimeRangeRequest`)
- `GET /timed-energy-consumption?from=...&to=...&interval=...` — Retrieve stored
- `POST /timed-energy-consumption/calculate` — Calculate on-demand (body: `TimeRangeRequest`)

### Tests to Write

**Unit Tests** (target: 80%):
- Aggregation calculation logic
- DTO mappings

**Integration Tests** (target: 80%):
- REST endpoint functionality
- Database operations

### Definition of Done

- [ ] All five implementation phases complete
- [ ] Services deployed to k3s cluster
- [ ] PowerConsumptionLogger successfully sends telegrams to TelegramService
- [ ] AggregationScheduler triggers aggregations at configured intervals
- [ ] EnergyMetricsService returns correct aggregation data

### AI Assistant Notes

**Patterns to follow:**
- Hexagonal architecture in each service
- REST clients using Spring WebClient or RestTemplate
- Shared DTOs in common-models (not domain models)

**Common pitfalls:**
- Don't share JPA entities across services; only share DTOs
- Ensure service URLs are configurable for different environments
- Handle HTTP failures gracefully with retries
- Don't trigger aggregation exactly at window boundary; telegrams arrive with ~10s delay
- Always verify post-window telegram exists before calculating (needed for boundary interpolation)
- Catch-up logic must respect data readiness; don't calculate if telegrams haven't arrived yet

**Key constraints:**
- Services must work on resource-constrained k3s cluster
- Each service owns its database tables exclusively

---

## Appendices

N/A

---

<!--
REVIEWER CHECKLIST (for spec PR reviews):

- [ ] Architecture diagram is clear and accurate
- [ ] API contracts are complete
- [ ] Implementation phases are appropriately sized
- [ ] Risks are identified with mitigations
-->