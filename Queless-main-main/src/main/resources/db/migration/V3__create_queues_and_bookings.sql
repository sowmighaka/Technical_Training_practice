-- V3: Create queues table (replaces the old simple queues table)
-- Queues now belong to a branch, have a status enum, capacity, prefix, and daily reset support.

CREATE TABLE queues (
    id                    BIGINT          NOT NULL AUTO_INCREMENT,
    branch_id             BIGINT          NOT NULL,
    queue_name            VARCHAR(150)    NOT NULL,
    prefix                VARCHAR(5)      NOT NULL DEFAULT 'A',
    description           VARCHAR(500)    NULL,
    status                VARCHAR(20)     NOT NULL DEFAULT 'OPEN',
    capacity              INT             NOT NULL DEFAULT 100,
    current_token         INT             NOT NULL DEFAULT 0,
    last_token            INT             NOT NULL DEFAULT 0,
    avg_service_minutes   INT             NOT NULL DEFAULT 5,
    queue_date            DATE            NOT NULL,
    created_at            DATETIME        NOT NULL,
    updated_at            DATETIME        NULL,

    CONSTRAINT pk_queues        PRIMARY KEY (id),
    CONSTRAINT fk_queue_branch  FOREIGN KEY (branch_id)
                                    REFERENCES branches(id)
                                    ON DELETE CASCADE,
    CONSTRAINT chk_queue_status CHECK (status IN ('OPEN','PAUSED','CLOSED'))
);

CREATE INDEX idx_queue_branch ON queues (branch_id);
CREATE INDEX idx_queue_date   ON queues (queue_date);
CREATE INDEX idx_queue_status ON queues (status);

-- ── Bookings ──────────────────────────────────────────────────────────────────
CREATE TABLE bookings (
    id             BIGINT          NOT NULL AUTO_INCREMENT,
    user_id        BIGINT          NOT NULL,
    queue_id       BIGINT          NOT NULL,
    token_number   INT             NOT NULL,
    token_display  VARCHAR(10)     NOT NULL,
    status         VARCHAR(20)     NOT NULL DEFAULT 'WAITING',
    queue_date     DATE            NOT NULL,
    booked_at      DATETIME        NOT NULL,
    called_at      DATETIME        NULL,
    served_at      DATETIME        NULL,
    completed_at   DATETIME        NULL,
    counter_id     BIGINT          NULL,

    CONSTRAINT pk_bookings          PRIMARY KEY (id),
    CONSTRAINT uq_booking_token     UNIQUE (queue_id, token_number, queue_date),
    CONSTRAINT fk_booking_user      FOREIGN KEY (user_id)
                                        REFERENCES users(id)
                                        ON DELETE RESTRICT,
    CONSTRAINT fk_booking_queue     FOREIGN KEY (queue_id)
                                        REFERENCES queues(id)
                                        ON DELETE RESTRICT,
    CONSTRAINT chk_booking_status   CHECK (status IN (
                                        'WAITING','CALLED','SERVING',
                                        'COMPLETED','CANCELLED','NO_SHOW',
                                        'SKIPPED','EXPIRED'))
);

CREATE INDEX idx_booking_user   ON bookings (user_id);
CREATE INDEX idx_booking_queue  ON bookings (queue_id);
CREATE INDEX idx_booking_status ON bookings (status);
CREATE INDEX idx_booking_date   ON bookings (queue_date);

-- ── Token Sequences ───────────────────────────────────────────────────────────
-- One row per queue per day. Atomic increment prevents duplicate tokens.
CREATE TABLE token_sequences (
    id           BIGINT  NOT NULL AUTO_INCREMENT,
    queue_id     BIGINT  NOT NULL,
    queue_date   DATE    NOT NULL,
    last_issued  INT     NOT NULL DEFAULT 0,

    CONSTRAINT pk_token_sequences   PRIMARY KEY (id),
    CONSTRAINT uq_token_seq         UNIQUE (queue_id, queue_date),
    CONSTRAINT fk_tokseq_queue      FOREIGN KEY (queue_id)
                                        REFERENCES queues(id)
                                        ON DELETE CASCADE
);
