package com.example.queueless.dto.report;

import java.time.LocalDate;

public class DailyReportDto {

    private LocalDate date;
    private long totalBookings;
    private long completed;
    private long cancelled;
    private long noShow;
    private long waiting;
    private double avgWaitMinutes;    // booked_at → called_at
    private double avgServiceMinutes; // called_at → completed_at
    private int peakHour;             // hour of day with most bookings (0-23)
    private long peakHourCount;

    public DailyReportDto() {}

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public long getTotalBookings() { return totalBookings; }
    public void setTotalBookings(long totalBookings) { this.totalBookings = totalBookings; }

    public long getCompleted() { return completed; }
    public void setCompleted(long completed) { this.completed = completed; }

    public long getCancelled() { return cancelled; }
    public void setCancelled(long cancelled) { this.cancelled = cancelled; }

    public long getNoShow() { return noShow; }
    public void setNoShow(long noShow) { this.noShow = noShow; }

    public long getWaiting() { return waiting; }
    public void setWaiting(long waiting) { this.waiting = waiting; }

    public double getAvgWaitMinutes() { return avgWaitMinutes; }
    public void setAvgWaitMinutes(double avgWaitMinutes) { this.avgWaitMinutes = avgWaitMinutes; }

    public double getAvgServiceMinutes() { return avgServiceMinutes; }
    public void setAvgServiceMinutes(double avgServiceMinutes) { this.avgServiceMinutes = avgServiceMinutes; }

    public int getPeakHour() { return peakHour; }
    public void setPeakHour(int peakHour) { this.peakHour = peakHour; }

    public long getPeakHourCount() { return peakHourCount; }
    public void setPeakHourCount(long peakHourCount) { this.peakHourCount = peakHourCount; }

    // Completion rate as percentage
    public double getCompletionRate() {
        if (totalBookings == 0) return 0;
        return Math.round((completed * 100.0 / totalBookings) * 10.0) / 10.0;
    }

    // Formatted peak hour e.g. "2 PM"
    public String getPeakHourFormatted() {
        if (peakHour == 0) return "12 AM";
        if (peakHour < 12) return peakHour + " AM";
        if (peakHour == 12) return "12 PM";
        return (peakHour - 12) + " PM";
    }
}
