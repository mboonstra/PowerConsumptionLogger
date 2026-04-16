# [Feature Title] - Implementation Spec

> **Jira Tracking**: [PROJECT-XXXX]  
> **Epic**: [PROJECT-YYYY] - [Epic Name]  
> **Status**: ![Draft](https://img.shields.io/badge/status-draft-yellow)  
> <!-- Status options: draft | in-review | approved | implementing | complete -->

**Business Context**: [Brief description of how this feature impacts operations. What happens if it fails? Why is this important?]

---

## 1. Executive Summary

[2-3 paragraphs describing the feature, its purpose, and business value. Include:]
- What problem does this solve?
- Who are the primary users?
- What is the expected outcome?

**Current State**: [Brief description of existing implementation, if any]  
**Target State**: [Brief description of the goal]

---

## 2. Current State Analysis

### Existing Code Locations

<!-- List existing files that will be modified or replaced -->

| File | Purpose | Action |
|------|---------|--------|
| `path/to/file.ts` | Description | Modify/Replace/Remove |

### Data Models

<!-- Document existing data structures that this feature interacts with -->

```typescript
// Existing relevant interfaces/types
```

### Pain Points

<!-- What problems exist with the current implementation? -->

- [ ] Pain point 1
- [ ] Pain point 2

---

## 3. Requirements

### Functional Requirements

<!-- Use FR-X numbering for traceability -->

| ID   | Requirement               | Priority |
|------|---------------------------|----------|
| FR-1 | [Requirement description] | P0/P1/P2 |
| FR-2 | [Requirement description] | P0/P1/P2 |

### Non-Functional Requirements

<!-- Performance, security, accessibility, etc. -->

| ID    | Requirement            | Metric      |
|-------|------------------------|-------------|
| NFR-1 | [e.g., Page load time] | < 2 seconds |
| NFR-2 | [e.g., Accessibility]  | WCAG 2.1 AA |

---

## 4. Technical Design

### Architecture Diagram

<!-- ASCII art or Mermaid diagram showing component relationships -->

```
┌─────────────────┐     ┌──────────────────┐     ┌─────────────────┐
│   Presentation  │────>│   Application    │────>│   Domain        │
│   (UI Layer)    │     │   (Use Cases)    │     │   (Entities)    │
└─────────────────┘     └──────────────────┘     └─────────────────┘
                                │
                                ▼
                        ┌──────────────────┐
                        │  Infrastructure  │
                        │  (External APIs) │
                        └──────────────────┘
```

### Types & Data Models

<!-- New interfaces/types for this feature -->

```typescript
interface NewFeatureEntity {
  id: string;
  // ... fields
}
```

### API Contracts

<!-- Document new or modified API endpoints -->

#### `[METHOD] /api/path/to/endpoint`

**Request:**
```typescript
{
  field: string;
}
```

**Response:**
```typescript
{
  result: SomeType;
}
```

**Error Codes:**

| Code | Meaning                         |
|------|---------------------------------|
| 400  | Bad request - [specific reason] |
| 404  | Resource not found              |

### State Management

<!-- Frontend state structure, if applicable -->

```typescript
interface FeatureState {
  // Data
  items: Item[];
  isLoading: boolean;
  error: string | null;

  // Actions
  fetchItems: () => Promise<void>;
  updateItem: (id: string, data: Partial<Item>) => void;
}
```

### Event Contracts

<!-- Real-time event structures, if applicable -->

**Channel/Topic**: `namespace.feature`

```typescript
interface FeatureUpdateEvent {
  type: "feature.update";
  ts: number;
  data: {
    // Event payload
  };
}
```

---

## 5. UI/UX Design

### Wireframes / Mockups

<!-- Include screenshots, Figma links, or ASCII art -->

```
┌─────────────────────────────────────┐
│ Header                    [Action]  │
├─────────────────────────────────────┤
│                                     │
│  ┌───────────────────────────────┐  │
│  │ Component Area                │  │
│  │                               │  │
│  └───────────────────────────────┘  │
│                                     │
│  [Button 1]  [Button 2]             │
└─────────────────────────────────────┘
```

### State Transitions

<!-- User flow and UI states -->

```mermaid
stateDiagram-v2
    [*] --> Idle
    Idle --> Loading: User Action
    Loading --> Success: API Response
    Loading --> Error: API Error
    Success --> Idle: Acknowledge
    Error --> Idle: Retry/Dismiss
```

### Error States

| State            | UI Behavior                    | User Action      |
|------------------|--------------------------------|------------------|
| Network error    | Error banner with retry button | Click retry      |
| Validation error | Inline field errors            | Fix and resubmit |
| Empty state      | Informative message            | N/A              |

---

## 6. Testing Strategy

### Test Pyramid

| Layer       | Coverage Target  | Focus Areas                                |
|-------------|------------------|--------------------------------------------|
| Unit        | 90%              | Domain services, utilities, pure functions |
| Integration | 80%              | Store actions, API adapters, hooks         |
| E2E         | Critical paths   | Happy path, key error scenarios            |

### Unit Test Scenarios

<!-- Specific test cases for domain logic -->

| Scenario    | Input        | Expected Output   |
|-------------|--------------|-------------------|
| [Test name] | [Input data] | [Expected result] |

### Integration Test Scenarios

- [ ] [Test case 1: Description]
- [ ] [Test case 2: Description]

### E2E Test Scenarios

- [ ] Happy path: [Description]
- [ ] Error handling: [Description]
- [ ] Edge case: [Description]

### Manual Test Scenarios

<!-- Tests that require human judgment or are impractical to automate -->

| Scenario    | Steps                      | Expected Result    | Why Manual?                                             |
|-------------|----------------------------|--------------------|---------------------------------------------------------|
| [Test name] | 1. Step one<br>2. Step two | [Expected outcome] | [e.g., Visual verification, complex setup, exploratory] |

**When to include manual tests:**
- Visual/UI verification that's hard to automate
- Exploratory testing for edge cases
- Integration with external systems (phone calls, hardware)
- User experience validation
- Accessibility testing requiring human judgment

### Edge Cases & Truth Tables

<!-- Document complex conditional logic -->

| Condition A | Condition B | Condition C | Expected Behavior |
|-------------|-------------|-------------|-------------------|
| true        | true        | true        | Behavior 1        |
| true        | true        | false       | Behavior 2        |
| ...         | ...         | ...         | ...               |

---

## 7. Implementation Phases

> This is just an example of potential phases, not a hard requirement.

<!-- Break down into reviewable PR chunks. Each phase = 1 PR -->

### Phase 1: [Foundation]

**Estimated PR Size**: S/M/L/XL

- [ ] Task 1
- [ ] Task 2
- [ ] Task 3

**Exit Criteria**: [What defines "done" for this phase]

### Phase 2: [Core Feature]

**Estimated PR Size**: S/M/L/XL

- [ ] Task 1
- [ ] Task 2

**Exit Criteria**: [What defines "done" for this phase]

### Phase 3: [Integration & Polish]

**Estimated PR Size**: S/M/L/XL

- [ ] Task 1
- [ ] Task 2

**Exit Criteria**: [What defines "done" for this phase]

---

## 8. Observability & SLOs

> Define how this feature will be measured, monitored, and when it's considered "healthy."

### Service Level Indicators (SLIs)

<!-- What metrics will you measure? Be specific about what "good" looks like. -->

| SLI                | Description                      | Measurement Method                             |
|--------------------|----------------------------------|------------------------------------------------|
| **Availability**   | Feature responds successfully    | `(successful requests / total requests) * 100` |
| **Latency**        | Response time for key operations | p50, p95, p99 from New Relic APM               |
| **Error Rate**     | Failed requests / exceptions     | Error count from New Relic Errors Inbox        |
| **Throughput**     | Requests per second capacity     | New Relic APM metrics                          |

### Service Level Objectives (SLOs)

<!-- What are your targets? Be realistic - 100% is not achievable. -->

| SLI           | SLO Target   | Measurement Window |
|---------------|--------------|--------------------|
| Availability  | 99.9%        | 30-day rolling     |
| Latency (p95) | < 500ms      | 30-day rolling     |
| Latency (p99) | < 1000ms     | 30-day rolling     |
| Error Rate    | < 0.1%       | 30-day rolling     |

### Error Budget

<!-- How much "failure" is acceptable before you stop feature work and focus on reliability? -->

| SLO                | Error Budget            | Budget Consumed Trigger             |
|--------------------|-------------------------|-------------------------------------|
| 99.9% availability | 43.8 min/month downtime | > 50% consumed = reliability focus  |
| < 0.1% error rate  | 1 in 1000 requests      | > 75% consumed = freeze deployments |

**Error Budget Policy:**
- [ ] When > 50% consumed: Prioritize reliability work over new features
- [ ] When > 75% consumed: Freeze non-critical deployments
- [ ] When > 100% consumed: All hands on reliability until budget recovers

### Monitoring & Alerting

#### Dashboards

| Dashboard           | Purpose                     | Location                 |
|---------------------|-----------------------------|--------------------------|
| [Feature] Overview  | Real-time health metrics    | New Relic Dashboard link |
| [Feature] Deep Dive | Debugging and investigation | New Relic Dashboard link |

#### Alerts

| Alert               | Condition                 | Severity   | Response                  |
|---------------------|---------------------------|------------|---------------------------|
| High Error Rate     | Error rate > 1% for 5 min | P1 - Page  | Investigate immediately   |
| Latency Degradation | p95 > 1s for 10 min       | P2 - Slack | Investigate within 1 hour |
| Availability Drop   | < 99% for 5 min           | P1 - Page  | Investigate immediately   |

#### Logging Requirements

| Log Event           | Level | Required Fields                           | Purpose         |
|---------------------|-------|-------------------------------------------|-----------------|
| Request received    | INFO  | `request_id`, `user_id`, `endpoint`       | Tracing         |
| Operation completed | INFO  | `request_id`, `duration_ms`, `status`     | SLI measurement |
| Error occurred      | ERROR | `request_id`, `error_type`, `stack_trace` | Debugging       |
| Business event      | INFO  | `event_type`, `entity_id`, `metadata`     | Audit trail     |

### Validation Checklist

<!-- Verify observability is properly implemented before release -->

- [ ] SLIs are being collected and visible in dashboards
- [ ] SLO targets are configured in monitoring system
- [ ] Alerts are configured and routed to correct channels
- [ ] Error budget tracking is enabled
- [ ] Logging includes all required fields
- [ ] Dashboards are accessible to on-call engineers
- [ ] Runbook exists for each P1/P2 alert

---

## 9. Rollback & Incident Response

> **MANDATORY SECTION** - All features require documented rollback procedures.

### Feature Flag

| Attribute         | Value                     |
|-------------------|---------------------------|
| **Flag Name**     | `feature-name-enabled`    |
| **Flag Type**     | Boolean / Multivariate    |
| **Default State** | `false` (off)             |
| **Scope**         | Workspace / User / Global |
| **Platform**      | LaunchDarkly / Custom     |

### Rollback Procedure

**Immediate (< 5 minutes):**
1. Disable feature flag
2. [Any other immediate actions]

**Full Rollback (if flag insufficient):**
1. [Git revert procedure]
2. [Database rollback, if applicable]
3. [Cache invalidation, if applicable]

### Incident Indicators

<!-- What signals that something is wrong? Reference SLOs from Section 8. -->

| Indicator                 | Detection Method             | Threshold           | SLO Reference       |
|---------------------------|------------------------------|---------------------|---------------------|
| SLO Breach - Availability | New Relic alert              | < SLO target        | §8 Availability SLO |
| SLO Breach - Latency      | New Relic APM alert          | > p95/p99 targets   | §8 Latency SLO      |
| SLO Breach - Error Rate   | New Relic Errors Inbox alert | > error rate target | §8 Error Rate SLO   |
| Error Budget Exhaustion   | New Relic SLM                | > 75% consumed      | §8 Error Budget     |
| User complaints           | Support tickets              | > 3 tickets/hour    | N/A                 |

### Communication Plan

| Stakeholder | Notification Method | When          |
|-------------|---------------------|---------------|
| Engineering | Slack #engineering  | Immediately   |
| Support     | Slack #support      | Within 15 min |
| Product     | Slack DM            | Within 30 min |

### Data Cleanup (if applicable)

<!-- What data changes need reverting? -->

- [ ] No data migration required
- [ ] Data migration is backwards-compatible
- [ ] Rollback requires data cleanup: [describe procedure]

---

## 10. Open Questions

### For Product

- [ ] Q: [Question about requirements or user experience]
- [ ] Q: [Question about edge cases]

### For Engineering

- [ ] Q: [Question about technical approach]
- [ ] Q: [Question about existing systems]

### For QA

- [ ] Q: [Question about test coverage]
- [ ] Q: [Question about test data requirements]

### For UI/UX

- [ ] Q: [Question about design decisions]
- [ ] Q: [Question about accessibility]

---

## 11. Dependencies

### Internal Dependencies

| Module/Service | Purpose      | Status                  |
|----------------|--------------|-------------------------|
| [Module name]  | [Why needed] | Available / In Progress |

### External Dependencies

| Service        | Purpose      | Documentation |
|----------------|--------------|---------------|
| [Service name] | [Why needed] | [Link]        |

---

## 12. Risks & Mitigations

| Risk               | Probability  | Impact       | Mitigation            |
|--------------------|--------------|--------------|-----------------------|
| [Risk description] | Low/Med/High | Low/Med/High | [Mitigation strategy] |

---

## 13. Acceptance Criteria

<!-- Checkboxes for Product/QA sign-off -->

### Functional

- [ ] [User can do X]
- [ ] [System responds with Y when Z]

### Performance

- [ ] [Page loads in < N seconds]
- [ ] [API responds in < N ms]

### Accessibility

- [ ] Keyboard navigation works
- [ ] Screen reader compatible
- [ ] Color contrast meets WCAG AA

### Security

- [ ] [Authentication required]
- [ ] [Authorization checks in place]
- [ ] [Input validation implemented]

---

## 14. References

### Related Specs

- [Link to related spec documents]

### Existing Implementation Files

- `path/to/existing/file.ts` - [Purpose]

### Documentation

- [Link to relevant docs]
- [Link to Figma designs]
- [Link to API documentation]

---

## 15. Implementation Focus

> **For implementers (human or AI)**: Start here. This section consolidates everything needed to build the feature without wading through review-focused content.

### Quick Context

<!-- 2-3 sentences max - what are we building and why? -->

[Brief description of the feature for someone who just needs to implement it]

### What to Build

<!-- Consolidate from §7 Implementation Phases - copy the task checklists here -->

**Phase 1: [Name]**
- [ ] Task 1
- [ ] Task 2

**Phase 2: [Name]**
- [ ] Task 1
- [ ] Task 2

<!-- Continue for all phases -->

### Contracts to Follow

<!-- Reference the key technical artifacts from §4 Technical Design -->

**Types/Interfaces**: See §4 Technical Design → Types & Data Models
```typescript
// Key interfaces the implementation must use:
interface ExampleEntity {
  id: string;
  // ... copy critical interfaces here for quick reference
}
```

**API Endpoints**: See §4 Technical Design → API Contracts
- `POST /api/endpoint` - [purpose]
- `GET /api/endpoint/:id` - [purpose]

**Events**: See §4 Technical Design → Event Contracts
- Channel: `namespace.feature` - [purpose]

### Tests to Write

<!-- Consolidate from §6 Testing Strategy -->

**Unit Tests** (target: 90%):
- [ ] [Key test scenario 1]
- [ ] [Key test scenario 2]

**Integration Tests** (target: 80%):
- [ ] [Key test scenario 1]
- [ ] [Key test scenario 2]

**E2E Tests**:
- [ ] [Critical path 1]
- [ ] [Critical path 2]

**Manual Tests** (if applicable):
- [ ] [Manual test scenario]

### Definition of Done

<!-- Copy from §13 Acceptance Criteria -->

- [ ] All implementation phases complete
- [ ] Tests passing with coverage targets met
- [ ] Feature flag implemented: `[flag-name]`
- [ ] Observability configured (dashboards, alerts)
- [ ] [Key acceptance criterion 1]
- [ ] [Key acceptance criterion 2]

### AI Assistant Notes

<!-- Optional: Add any context that helps AI assistants implement correctly -->

**Patterns to follow**:
- [Reference existing similar code: `path/to/example.ts`]
- [Architecture pattern to use]

**Common pitfalls**:
- [Thing to avoid #1]
- [Thing to avoid #2]

**Key constraints**:
- [Important constraint from NFRs]
- [Security consideration]

---

## Appendices

### Appendix A: [Title]

[Additional detailed information that supports the spec but isn't core to understanding it]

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
