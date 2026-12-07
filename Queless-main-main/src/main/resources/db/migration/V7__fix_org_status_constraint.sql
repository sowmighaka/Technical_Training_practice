-- V7: Add REJECTED to organisations status CHECK constraint
-- MySQL does not support ALTER TABLE ... DROP CONSTRAINT for CHECK constraints easily,
-- so we drop and re-add it.

ALTER TABLE organisations
    DROP CONSTRAINT chk_org_status;

ALTER TABLE organisations
    ADD CONSTRAINT chk_org_status
        CHECK (status IN ('PENDING','ACTIVE','SUSPENDED','REJECTED','CLOSED'));
