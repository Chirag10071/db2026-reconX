# ADR-0001 — Partition the `trades` table by `trade_date`

- Status: Accepted
- Date: 2026-07-28
- Deciders: ReconX Team

## Context

ReconX processes approximately 50,000 trades each day and retains trade history for five years, resulting in roughly 91 million rows. Most reconciliation jobs, dashboards, and analyst searches filter by trade date.

Alternatives considered:

- Single large table
- Hash partitioning
- Range partitioning by trade_date

## Decision

Partition the `trades` table using PostgreSQL RANGE partitioning on `trade_date`.

Monthly partitions are created with a default partition for unexpected dates. The primary key is `(id, trade_date)` to satisfy PostgreSQL partitioning requirements.

## Consequences

### Positive

- Partition pruning improves query performance.
- Archiving older data becomes easier.
- Smaller indexes reduce maintenance costs.

### Negative

- Composite primary keys increase application complexity.
- Partitions must be managed periodically.
- Global uniqueness constraints become more difficult.