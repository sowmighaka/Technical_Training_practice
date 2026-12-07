-- V5: Create notifications table

CREATE TABLE notifications (
    id          BIGINT          NOT NULL AUTO_INCREMENT,
    user_id     BIGINT          NOT NULL,
    booking_id  BIGINT          NULL,
    type        VARCHAR(40)     NOT NULL,
    channel     VARCHAR(10)     NOT NULL DEFAULT 'IN_APP',
    message     VARCHAR(500)    NOT NULL,
    is_read     TINYINT(1)      NOT NULL DEFAULT 0,
    created_at  DATETIME        NOT NULL,

    CONSTRAINT pk_notifications     PRIMARY KEY (id),
    CONSTRAINT fk_notif_user        FOREIGN KEY (user_id)    REFERENCES users(id)    ON DELETE CASCADE,
    CONSTRAINT fk_notif_booking     FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE SET NULL
);

CREATE INDEX idx_notif_user    ON notifications (user_id);
CREATE INDEX idx_notif_read    ON notifications (is_read);
CREATE INDEX idx_notif_created ON notifications (created_at);
