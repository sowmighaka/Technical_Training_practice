-- V2: Create organisations, branches, operating_hours, audit_logs

-- ── Organisations ─────────────────────────────────────────────────────────────
CREATE TABLE organisations (
    id           BIGINT          NOT NULL AUTO_INCREMENT,
    name         VARCHAR(150)    NOT NULL,
    slug         VARCHAR(100)    NOT NULL,
    category     VARCHAR(80)     NULL,
    description  VARCHAR(500)    NULL,
    website      VARCHAR(200)    NULL,
    phone        VARCHAR(20)     NULL,
    email        VARCHAR(150)    NULL,
    owner_id     BIGINT          NOT NULL,
    status       VARCHAR(20)     NOT NULL DEFAULT 'PENDING',
    approved_at  DATETIME        NULL,
    created_at   DATETIME        NOT NULL,
    updated_at   DATETIME        NULL,

    CONSTRAINT pk_organisations         PRIMARY KEY (id),
    CONSTRAINT uq_organisations_slug    UNIQUE (slug),
    CONSTRAINT fk_org_owner             FOREIGN KEY (owner_id)
                                            REFERENCES users(id)
                                            ON DELETE RESTRICT,
    CONSTRAINT chk_org_status           CHECK (status IN ('PENDING','ACTIVE','SUSPENDED','CLOSED'))
);

CREATE INDEX idx_org_slug   ON organisations (slug);
CREATE INDEX idx_org_owner  ON organisations (owner_id);
CREATE INDEX idx_org_status ON organisations (status);

-- ── Branches ──────────────────────────────────────────────────────────────────
CREATE TABLE branches (
    id               BIGINT          NOT NULL AUTO_INCREMENT,
    organisation_id  BIGINT          NOT NULL,
    name             VARCHAR(150)    NOT NULL,
    address          VARCHAR(300)    NULL,
    city             VARCHAR(100)    NULL,
    state            VARCHAR(100)    NULL,
    phone            VARCHAR(20)     NULL,
    timezone         VARCHAR(60)     NOT NULL DEFAULT 'Asia/Kolkata',
    active           TINYINT(1)      NOT NULL DEFAULT 1,
    created_at       DATETIME        NOT NULL,
    updated_at       DATETIME        NULL,

    CONSTRAINT pk_branches      PRIMARY KEY (id),
    CONSTRAINT fk_branch_org    FOREIGN KEY (organisation_id)
                                    REFERENCES organisations(id)
                                    ON DELETE CASCADE
);

CREATE INDEX idx_branch_org  ON branches (organisation_id);
CREATE INDEX idx_branch_city ON branches (city);

-- ── Operating Hours ───────────────────────────────────────────────────────────
CREATE TABLE operating_hours (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    branch_id    BIGINT      NOT NULL,
    day_of_week  VARCHAR(10) NOT NULL,
    open_time    TIME        NULL,
    close_time   TIME        NULL,
    is_closed    TINYINT(1)  NOT NULL DEFAULT 0,

    CONSTRAINT pk_operating_hours       PRIMARY KEY (id),
    CONSTRAINT uq_branch_day            UNIQUE (branch_id, day_of_week),
    CONSTRAINT fk_ophours_branch        FOREIGN KEY (branch_id)
                                            REFERENCES branches(id)
                                            ON DELETE CASCADE
);

-- ── Audit Logs ────────────────────────────────────────────────────────────────
CREATE TABLE audit_logs (
    id           BIGINT          NOT NULL AUTO_INCREMENT,
    actor_id     BIGINT          NULL,
    action       VARCHAR(80)     NOT NULL,
    entity_type  VARCHAR(50)     NULL,
    entity_id    BIGINT          NULL,
    details      TEXT            NULL,
    ip_address   VARCHAR(45)     NULL,
    created_at   DATETIME        NOT NULL,

    CONSTRAINT pk_audit_logs    PRIMARY KEY (id),
    CONSTRAINT fk_audit_actor   FOREIGN KEY (actor_id)
                                    REFERENCES users(id)
                                    ON DELETE SET NULL
);

CREATE INDEX idx_audit_actor      ON audit_logs (actor_id);
CREATE INDEX idx_audit_entity     ON audit_logs (entity_type, entity_id);
CREATE INDEX idx_audit_created_at ON audit_logs (created_at);
