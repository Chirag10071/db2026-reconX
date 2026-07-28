-- Lock Database
UPDATE databasechangeloglock SET LOCKED = TRUE, LOCKEDBY = 'codespaces-d19048 (172.18.0.1)', LOCKGRANTED = NOW() WHERE ID = 1 AND LOCKED = FALSE;

-- *********************************************************************
-- Rollback to 'release-1.0' Script
-- *********************************************************************
-- Change Log: src/main/resources/db/changelog/db.changelog-master.xml
-- Ran at: 7/28/26, 11:09 AM
-- Against: reconx_user@jdbc:postgresql://localhost:5432/reconx
-- Liquibase version: 4.31.1
-- *********************************************************************

-- Rolling Back ChangeSet: src/main/resources/db/changelog/changes/008-seed.xml::008-seed-users::trainer
DELETE FROM users;

DELETE FROM databasechangelog WHERE ID = '008-seed-users' AND AUTHOR = 'trainer' AND FILENAME = 'src/main/resources/db/changelog/changes/008-seed.xml';

-- Rolling Back ChangeSet: src/main/resources/db/changelog/changes/008-seed.xml::008-seed-instruments::trainer
DELETE FROM instruments;

DELETE FROM databasechangelog WHERE ID = '008-seed-instruments' AND AUTHOR = 'trainer' AND FILENAME = 'src/main/resources/db/changelog/changes/008-seed.xml';

-- Rolling Back ChangeSet: src/main/resources/db/changelog/changes/008-seed.xml::008-seed-counterparties::trainer
DELETE FROM counterparties;

DELETE FROM databasechangelog WHERE ID = '008-seed-counterparties' AND AUTHOR = 'trainer' AND FILENAME = 'src/main/resources/db/changelog/changes/008-seed.xml';

-- Rolling Back ChangeSet: src/main/resources/db/changelog/changes/007-users-rbac.xml::007-create-users::trainer
DROP TABLE users;

DELETE FROM databasechangelog WHERE ID = '007-create-users' AND AUTHOR = 'trainer' AND FILENAME = 'src/main/resources/db/changelog/changes/007-users-rbac.xml';

-- Rolling Back ChangeSet: src/main/resources/db/changelog/changes/006-audit-and-recon.xml::006-create-recon-jobs::trainer
ALTER TABLE recon_breaks DROP CONSTRAINT fk_recon_breaks_trade;

DROP TABLE recon_breaks;

DELETE FROM databasechangelog WHERE ID = '006-create-recon-jobs' AND AUTHOR = 'trainer' AND FILENAME = 'src/main/resources/db/changelog/changes/006-audit-and-recon.xml';

-- Rolling Back ChangeSet: src/main/resources/db/changelog/changes/006-audit-and-recon.xml::006-create-recon-breaks::trainer
DROP TABLE recon_breaks;

DELETE FROM databasechangelog WHERE ID = '006-create-recon-breaks' AND AUTHOR = 'trainer' AND FILENAME = 'src/main/resources/db/changelog/changes/006-audit-and-recon.xml';

-- Rolling Back ChangeSet: src/main/resources/db/changelog/changes/006-audit-and-recon.xml::006-create-audit-log::trainer
DROP TABLE audit_log;

DELETE FROM databasechangelog WHERE ID = '006-create-audit-log' AND AUTHOR = 'trainer' AND FILENAME = 'src/main/resources/db/changelog/changes/006-audit-and-recon.xml';

-- Rolling Back ChangeSet: src/main/resources/db/changelog/changes/005-mat-views.xml::005-mv-daily-recon-summary::trainer
DROP MATERIALIZED VIEW IF EXISTS mv_daily_recon_summary;

DELETE FROM databasechangelog WHERE ID = '005-mv-daily-recon-summary' AND AUTHOR = 'trainer' AND FILENAME = 'src/main/resources/db/changelog/changes/005-mat-views.xml';

-- Rolling Back ChangeSet: src/main/resources/db/changelog/changes/004-partitioning.xml::004-partition-trades::student
DROP TABLE IF EXISTS trades CASCADE;

                ALTER TABLE trades_legacy
                    RENAME TO trades;

DELETE FROM databasechangelog WHERE ID = '004-partition-trades' AND AUTHOR = 'student' AND FILENAME = 'src/main/resources/db/changelog/changes/004-partitioning.xml';

-- Rolling Back ChangeSet: src/main/resources/db/changelog/changes/003-jsonb.xml::003-jsonb-on-instruments::trainer
DROP INDEX IF EXISTS idx_instruments_metadata_gin;

ALTER TABLE instruments DROP COLUMN metadata;

DELETE FROM databasechangelog WHERE ID = '003-jsonb-on-instruments' AND AUTHOR = 'trainer' AND FILENAME = 'src/main/resources/db/changelog/changes/003-jsonb.xml';

-- Rolling Back ChangeSet: src/main/resources/db/changelog/db.changelog-master.xml::tag-release-1-0::trainer
DELETE FROM databasechangelog WHERE ID = 'tag-release-1-0' AND AUTHOR = 'trainer' AND FILENAME = 'src/main/resources/db/changelog/db.changelog-master.xml';

-- Release Database Lock
UPDATE databasechangeloglock SET LOCKED = FALSE, LOCKEDBY = NULL, LOCKGRANTED = NULL WHERE ID = 1;

