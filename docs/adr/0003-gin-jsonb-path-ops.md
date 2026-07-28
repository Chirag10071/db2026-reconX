# ADR-0003 — Use a GIN index with jsonb_path_ops for metadata

- Status: Accepted
- Date: 2026-07-28
- Deciders: ReconX Team

## Context

ReconX frequently searches JSONB metadata using containment operators. Standard B-tree indexes do not efficiently support JSONB containment queries.

Alternatives considered:

- B-tree index
- GIN jsonb_ops
- GIN jsonb_path_ops

## Decision

Create a GIN index using `jsonb_path_ops` on the `metadata` column.

This provides efficient containment searches while minimizing index size.

## Consequences

### Positive

- Fast JSONB containment queries.
- Smaller index than `jsonb_ops`.
- Better query performance for reconciliation searches.

### Negative

- Optimized for containment operations only.
- Additional storage overhead.
- Specialized PostgreSQL feature.