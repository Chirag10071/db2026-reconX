Write an ADR in Michael Nygard format.

System: ReconX

Decision:
Use a GIN jsonb_path_ops index for JSONB metadata.

Alternatives:
- B-tree
- GIN jsonb_ops
- GIN jsonb_path_ops

Constraints:
- Fast containment queries
- PostgreSQL 16
- Efficient index size

Status: Accepted