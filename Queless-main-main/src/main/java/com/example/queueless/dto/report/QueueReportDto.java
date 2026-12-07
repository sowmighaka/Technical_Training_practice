package com.example.queueless.dto.report;

public class QueueReportDto {

    private Long queueId;
    private String queueName;
    private String branchName;
    private long totalBookings;
    private long completed;
    private long cancelled;
    private long noShow;
    private double avgWaitMinutes;
    private double avgServiceMinutes;
    private int peakHour;

    public QueueReportDto() {}

    public Long getQueueId() { return queueId; }
    public void setQueueId(Long queueId) { this.queueId = queueId; }

    public String getQueueName() { return queueName; }
    public void setQueueName(String queueName) { this.queueName = queueName; }

    public String getBranchName() { return branchName; }
    public void setBranchName(String branchName) { this.branchName = branchName; }

    public long getTotalBookings() { return totalBookings; }
    public void setTotalBookings(long totalBookings) { this.totalBookings = totalBookings; }

    public long getCompleted() { return completed; }
    public void setCompleted(long completed) { this.completed = completed; }

    public long getCancelled() { return cancelled; }
    public void setCancelled(long cancelled) { this.cancelled = cancelled; }

    public long getNoShow() { return noShow; }
    public void setNoShow(long noShow) { this.noShow = noShow; }

    public double getAvgWaitMinutes() { return avgWaitMinutes; }
    public void setAvgWaitMinutes(double avgWaitMinutes) { this.avgWaitMinutes = avgWaitMinutes; }

    public double getAvgServiceMinutes() { return avgServiceMinutes; }
    public void setAvgServiceMinutes(double avgServiceMinutes) { this.avgServiceMinutes = avgServiceMinutes; }

    public int getPeakHour() { return peakHour; }
    public void setPeakHour(int peakHour) { this.peakHour = peakHour; }

    public double getCompletionRate() {
        if (totalBookings == 0) return 0;
        return Math.round((completed * 100.0 / totalBookings) * 10.0) / 10.0;
    }
}
