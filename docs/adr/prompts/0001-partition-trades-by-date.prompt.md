Write an ADR in Michael Nygard format.

System: ReconX

Stack:
PostgreSQL 16, Spring Boot 3, Liquibase, Kafka, React

Scale:
50,000 trades/day
5-year retention
91 million rows

Decision:
Partition trades by trade_date.

Alternatives:
- Single table
- Hash partitioning
- Range partitioning

Constraints:
- PostgreSQL partitioning rules
- Fast reconciliation queries
- Easy archival

Status: Accepted