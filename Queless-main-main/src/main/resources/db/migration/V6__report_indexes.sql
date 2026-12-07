-- V6: Performance indexes for analytics queries
-- These composite indexes make report queries fast even with millions of rows.

-- Most report queries filter by queue_date + status
CREATE INDEX idx_booking_date_status
    ON bookings (queue_date, status);

-- For org-level reports joining through queue → branch → organisation
CREATE INDEX idx_queue_branch_date
    ON queues (branch_id, queue_date);

-- For hourly distribution queries on booked_at
CREATE INDEX idx_booking_booked_at
    ON bookings (booked_at);
