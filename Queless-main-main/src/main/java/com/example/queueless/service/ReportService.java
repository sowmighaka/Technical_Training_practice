package com.example.queueless.service;

import com.example.queueless.dto.report.DailyReportDto;
import com.example.queueless.dto.report.HourlyCountDto;
import com.example.queueless.dto.report.QueueReportDto;
import com.example.queueless.repository.BookingRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final BookingRepository bookingRepository;

    public ReportService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    // ── Daily report for today ────────────────────────────────────────────────
    public DailyReportDto getDailyReport(Long orgId, LocalDate date) {

        DailyReportDto dto = new DailyReportDto();
        dto.setDate(date);

        List<Object[]> statusCounts =
                bookingRepository.countByStatusForOrgAndDate(orgId, date);

        long total = 0, completed = 0, cancelled = 0, noShow = 0, waiting = 0;
        for (Object[] row : statusCounts) {
            String status = (String) row[0];
            long count = (Long) row[1];
            total += count;
            switch (status) {
                case "COMPLETED" -> completed = count;
                case "CANCELLED" -> cancelled = count;
                case "NO_SHOW"   -> noShow    = count;
                case "WAITING"   -> waiting   = count;
            }
        }

        dto.setTotalBookings(total);
        dto.setCompleted(completed);
        dto.setCancelled(cancelled);
        dto.setNoShow(noShow);
        dto.setWaiting(waiting);

        // Avg wait and service times
        Double avgWait = bookingRepository.avgWaitMinutesForOrg(orgId, date, date);
        Double avgSvc  = bookingRepository.avgServiceMinutesForOrg(orgId, date, date);
        dto.setAvgWaitMinutes(avgWait != null ? Math.round(avgWait * 10.0) / 10.0 : 0);
        dto.setAvgServiceMinutes(avgSvc != null ? Math.round(avgSvc * 10.0) / 10.0 : 0);

        // Peak hour
        List<Object[]> hourly = bookingRepository.hourlyCountsForOrgAndDate(orgId, date);
        int peakHour = 0; long peakCount = 0;
        for (Object[] row : hourly) {
            long cnt = ((Number) row[1]).longValue();
            if (cnt > peakCount) {
                peakCount = cnt;
                peakHour  = ((Number) row[0]).intValue();
            }
        }
        dto.setPeakHour(peakHour);
        dto.setPeakHourCount(peakCount);

        return dto;
    }

    // ── Range report (last 7 or 30 days) ─────────────────────────────────────
    public DailyReportDto getRangeReport(Long orgId, LocalDate from, LocalDate to) {

        DailyReportDto dto = new DailyReportDto();
        dto.setDate(to);

        List<Object[]> statusCounts =
                bookingRepository.countByStatusForOrgAndRange(orgId, from, to);

        long total = 0, completed = 0, cancelled = 0, noShow = 0, waiting = 0;
        for (Object[] row : statusCounts) {
            String status = (String) row[0];
            long count = (Long) row[1];
            total += count;
            switch (status) {
                case "COMPLETED" -> completed = count;
                case "CANCELLED" -> cancelled = count;
                case "NO_SHOW"   -> noShow    = count;
                case "WAITING"   -> waiting   = count;
            }
        }

        dto.setTotalBookings(total);
        dto.setCompleted(completed);
        dto.setCancelled(cancelled);
        dto.setNoShow(noShow);
        dto.setWaiting(waiting);

        Double avgWait = bookingRepository.avgWaitMinutesForOrg(orgId, from, to);
        Double avgSvc  = bookingRepository.avgServiceMinutesForOrg(orgId, from, to);
        dto.setAvgWaitMinutes(avgWait != null ? Math.round(avgWait * 10.0) / 10.0 : 0);
        dto.setAvgServiceMinutes(avgSvc != null ? Math.round(avgSvc * 10.0) / 10.0 : 0);

        return dto;
    }

    // ── Daily trend data for chart (last N days) ──────────────────────────────
    public Map<String, Long> getDailyTrend(Long orgId, int days) {
        LocalDate to   = LocalDate.now();
        LocalDate from = to.minusDays(days - 1);

        List<Object[]> rows = bookingRepository.dailyCountsForOrg(orgId, from, to);

        // Pre-fill all dates with 0 so chart has no gaps
        Map<String, Long> trend = new LinkedHashMap<>();
        for (int i = days - 1; i >= 0; i--) {
            trend.put(to.minusDays(i).toString(), 0L);
        }
        for (Object[] row : rows) {
            trend.put(row[0].toString(), (Long) row[1]);
        }
        return trend;
    }

    // ── Hourly distribution for chart ─────────────────────────────────────────
    public List<HourlyCountDto> getHourlyDistribution(Long orgId, LocalDate date) {
        List<Object[]> rows = bookingRepository.hourlyCountsForOrgAndDate(orgId, date);

        // Fill all 24 hours
        long[] counts = new long[24];
        for (Object[] row : rows) {
            int hour = ((Number) row[0]).intValue();
            counts[hour] = ((Number) row[1]).longValue();
        }

        List<HourlyCountDto> result = new ArrayList<>();
        for (int h = 0; h < 24; h++) {
            result.add(new HourlyCountDto(h, counts[h]));
        }
        return result;
    }

    // ── Per-queue breakdown ───────────────────────────────────────────────────
    public List<QueueReportDto> getQueueBreakdown(Long orgId, LocalDate from, LocalDate to) {
        List<Object[]> rows = bookingRepository.perQueueStatsForOrg(orgId, from, to);

        return rows.stream().map(row -> {
            QueueReportDto q = new QueueReportDto();
            q.setQueueId(((Number) row[0]).longValue());
            q.setQueueName((String) row[1]);
            q.setBranchName((String) row[2]);
            q.setTotalBookings(((Number) row[3]).longValue());
            q.setCompleted(row[4] != null ? ((Number) row[4]).longValue() : 0);
            q.setCancelled(row[5] != null ? ((Number) row[5]).longValue() : 0);
            q.setNoShow(row[6] != null    ? ((Number) row[6]).longValue() : 0);
            return q;
        }).collect(Collectors.toList());
    }

    // ── CSV export ────────────────────────────────────────────────────────────
    public String exportDailyCsv(Long orgId, LocalDate from, LocalDate to) {
        List<Object[]> rows = bookingRepository.dailyCountsForOrg(orgId, from, to);

        StringBuilder sb = new StringBuilder();
        sb.append("Date,Total Bookings\n");
        for (Object[] row : rows) {
            sb.append(row[0]).append(",").append(row[1]).append("\n");
        }
        return sb.toString();
    }

    public String exportQueueCsv(Long orgId, LocalDate from, LocalDate to) {
        List<QueueReportDto> queues = getQueueBreakdown(orgId, from, to);

        StringBuilder sb = new StringBuilder();
        sb.append("Queue,Branch,Total,Completed,Cancelled,No Show,Completion Rate\n");
        for (QueueReportDto q : queues) {
            sb.append(q.getQueueName()).append(",")
              .append(q.getBranchName()).append(",")
              .append(q.getTotalBookings()).append(",")
              .append(q.getCompleted()).append(",")
              .append(q.getCancelled()).append(",")
              .append(q.getNoShow()).append(",")
              .append(q.getCompletionRate()).append("%\n");
        }
        return sb.toString();
    }
}
