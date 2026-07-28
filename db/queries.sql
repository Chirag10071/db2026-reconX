-- ============================================================================
-- TICKET-ADV011 — Recursive CTE: Trade Lifecycle Rollup
-- ============================================================================

WITH RECURSIVE trade_lifecycle AS (

    ---------------------------------------------------------------------------
    -- Base case: every trade starts at EXECUTION
    ---------------------------------------------------------------------------
    SELECT
        t.id                         AS trade_id,
        t.trade_ref,
        1                            AS stage,
        'EXECUTION'                  AS stage_name,
        t.created_at                 AS event_at,
        t.status                     AS event_status
    FROM trades t
    WHERE t.deleted_at IS NULL

    UNION ALL

    ---------------------------------------------------------------------------
    -- Recursive step: progress one stage at a time
    ---------------------------------------------------------------------------
    SELECT
        tl.trade_id,
        tl.trade_ref,
        tl.stage + 1,

        CASE tl.stage
            WHEN 1 THEN 'CONFIRMATION'
            WHEN 2 THEN 'SETTLEMENT'
            WHEN 3 THEN 'RECON_BREAK'
            WHEN 4 THEN 'RESOLUTION'
        END AS stage_name,

        CASE tl.stage
            WHEN 1 THEN tl.event_at + INTERVAL '1 minute'
            WHEN 2 THEN COALESCE(s.settlement_date::timestamp, tl.event_at)
            WHEN 3 THEN COALESCE(rb.created_at, tl.event_at)
            WHEN 4 THEN COALESCE(rb.modified_at, tl.event_at)
        END AS event_at,

        CASE tl.stage
            WHEN 1 THEN 'CONFIRMED'
            WHEN 2 THEN COALESCE(s.status, 'PENDING')
            WHEN 3 THEN COALESCE(rb.status, 'OPEN')
            WHEN 4 THEN
                CASE
                    WHEN rb.status = 'OPEN'
                        THEN 'UNRESOLVED'
                    ELSE 'RESOLVED'
                END
        END AS event_status

    FROM trade_lifecycle tl

    LEFT JOIN settlements s
        ON s.trade_id = tl.trade_id

    LEFT JOIN recon_breaks rb
        ON rb.trade_id = tl.trade_id

    ---------------------------------------------------------------------------
    -- Termination guard
    ---------------------------------------------------------------------------
    WHERE tl.stage < 5
)

SELECT
    trade_id,
    trade_ref,
    stage,
    stage_name,
    event_at,
    event_status
FROM trade_lifecycle
ORDER BY
    trade_id,
    stage;