-- V4: Queue counters, token sequences, queue events

CREATE TABLE queue_counters (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    queue_id        BIGINT      NOT NULL,
    counter_number  INT         NOT NULL,
    label           VARCHAR(50) NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    staff_id        BIGINT      NULL,
    created_at      DATETIME    NOT NULL,

    CONSTRAINT pk_queue_counters    PRIMARY KEY (id),
    CONSTRAINT fk_counter_queue     FOREIGN KEY (queue_id) REFERENCES queues(id) ON DELETE CASCADE,
    CONSTRAINT fk_counter_staff     FOREIGN KEY (staff_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE queue_events (
    id          BIGINT          NOT NULL AUTO_INCREMENT,
    queue_id    BIGINT          NOT NULL,
    booking_id  BIGINT          NULL,
    event_type  VARCHAR(30)     NOT NULL,
    actor_id    BIGINT          NULL,
    notes       VARCHAR(300)    NULL,
    created_at  DATETIME        NOT NULL,

    CONSTRAINT pk_queue_events      PRIMARY KEY (id),
    CONSTRAINT fk_event_queue       FOREIGN KEY (queue_id)   REFERENCES queues(id)   ON DELETE CASCADE,
    CONSTRAINT fk_event_booking     FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE SET NULL,
    CONSTRAINT fk_event_actor       FOREIGN KEY (actor_id)   REFERENCES users(id)    ON DELETE SET NULL
);

CREATE INDEX idx_event_queue ON queue_events (queue_id);
