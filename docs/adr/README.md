# ReconX Architecture Decision Records (ADR)

This project uses the Michael Nygard ADR format to document architectural decisions.

Every ADR should include:

- Title
- Status
- Context
- Decision
- Consequences

## Prompt Template

You are an enterprise software architect. Write an Architecture Decision Record
(ADR) in the Michael Nygard format (Title, Status, Context, Decision,
Consequences) for the following decision.

System: ReconX, a near-production trade reconciliation platform.

Stack:
- PostgreSQL 16
- Spring Boot 3
- Liquibase
- Kafka
- React

Scale:
- ~50,000 trades/day
- 5-year retention
- ~91 million rows at steady state
- 10 concurrent reconciliation analysts

Decision to record:
<ONE LINE DESCRIBING THE DECISION>

Alternatives considered:
<List 2-3>

Constraints:
<List 2-3>

Output:
Markdown only.
Keep under 300 words.
Include:

Status: Accepted
Date: <YYYY-MM-DD>