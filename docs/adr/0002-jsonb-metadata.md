# ADR-0002 — Store instrument metadata in JSONB

- Status: Accepted
- Date: 2026-07-28
- Deciders: ReconX Team

## Context

Different financial instruments require different metadata such as sector, issuer, coupon rate, maturity, or dividend yield. Creating relational columns for every possible attribute would produce a sparse and inflexible schema.

Alternatives considered:

- Fully normalized tables
- Entity-Attribute-Value model
- PostgreSQL JSONB

## Decision

Store flexible instrument attributes in a JSONB column named `metadata`.

Core business attributes remain relational while optional properties are stored inside JSONB.

## Consequences

### Positive

- Flexible schema evolution.
- No database migration for every new attribute.
- Cleaner relational schema.

### Negative

- Application validates JSON structure.
- JSON queries require specialized indexes.
- Slightly higher storage overhead.