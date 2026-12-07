package com.example.queueless.dto.report;

public class HourlyCountDto {

    private int hour;
    private long count;

    public HourlyCountDto(int hour, long count) {
        this.hour = hour;
        this.count = count;
    }

    public int getHour() { return hour; }
    public long getCount() { return count; }

    public String getHourFormatted() {
        if (hour == 0)  return "12 AM";
        if (hour < 12)  return hour + " AM";
        if (hour == 12) return "12 PM";
        return (hour - 12) + " PM";
    }
}
