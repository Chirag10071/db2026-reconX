Write an ADR in Michael Nygard format.

System: ReconX

Decision:
Store flexible instrument metadata in a JSONB column.

Alternatives:
- Normalized tables
- EAV model
- JSONB

Constraints:
- Flexible schema
- PostgreSQL 16
- Liquibase migrations

Status: Accepted