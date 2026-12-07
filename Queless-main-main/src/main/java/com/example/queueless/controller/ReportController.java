package com.example.queueless.controller;

import com.example.queueless.entity.Organisation;
import com.example.queueless.service.OrganisationService;
import com.example.queueless.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/org/reports")
public class ReportController {

    private final ReportService reportService;
    private final OrganisationService organisationService;

    public ReportController(ReportService reportService,
                            OrganisationService organisationService) {
        this.reportService = reportService;
        this.organisationService = organisationService;
    }

    // ── Daily report page ─────────────────────────────────────────────────────
    @GetMapping("/daily")
    public String dailyReport(
            @RequestParam(required = false) Long orgId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "7") int days,
            Model model,
            Principal principal) {

        List<Organisation> orgs = organisationService.findByOwner(principal.getName());
        model.addAttribute("orgs", orgs);

        if (orgId == null && !orgs.isEmpty()) orgId = orgs.get(0).getId();
        if (date == null) date = LocalDate.now();

        if (orgId != null) {
            LocalDate from = date.minusDays(days - 1);

            model.addAttribute("selectedOrgId", orgId);
            model.addAttribute("selectedDate", date);
            model.addAttribute("days", days);

            // Today's summary
            model.addAttribute("todayReport",
                    reportService.getDailyReport(orgId, date));

            // Range summary
            model.addAttribute("rangeReport",
                    reportService.getRangeReport(orgId, from, date));

            // Trend chart data (JSON arrays for Chart.js)
            var trend = reportService.getDailyTrend(orgId, days);
            model.addAttribute("trendLabels",  toJsonArray(trend.keySet().stream().toList()));
            model.addAttribute("trendData",    toJsonArray(trend.values().stream().map(Object::toString).toList()));

            // Hourly distribution chart
            var hourly = reportService.getHourlyDistribution(orgId, date);
            model.addAttribute("hourlyLabels", toJsonArray(hourly.stream().map(h -> h.getHourFormatted()).toList()));
            model.addAttribute("hourlyData",   toJsonArray(hourly.stream().map(h -> String.valueOf(h.getCount())).toList()));
        }

        return "reports/daily";
    }

    // ── Queue breakdown page ──────────────────────────────────────────────────
    @GetMapping("/queues")
    public String queueReport(
            @RequestParam(required = false) Long orgId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            Model model,
            Principal principal) {

        List<Organisation> orgs = organisationService.findByOwner(principal.getName());
        model.addAttribute("orgs", orgs);

        if (orgId == null && !orgs.isEmpty()) orgId = orgs.get(0).getId();
        if (to   == null) to   = LocalDate.now();
        if (from == null) from = to.minusDays(29);

        if (orgId != null) {
            model.addAttribute("selectedOrgId", orgId);
            model.addAttribute("from", from);
            model.addAttribute("to",   to);
            model.addAttribute("queueStats",
                    reportService.getQueueBreakdown(orgId, from, to));
        }

        return "reports/queues";
    }

    // ── CSV export: daily trend ───────────────────────────────────────────────
    @GetMapping("/export/daily")
    public ResponseEntity<byte[]> exportDaily(
            @RequestParam Long orgId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            Principal principal) {

        // Tenant check
        organisationService.findByIdForOwner(orgId, principal.getName());

        String csv = reportService.exportDailyCsv(orgId, from, to);
        return csvResponse(csv, "daily-report-" + from + "-to-" + to + ".csv");
    }

    // ── CSV export: queue breakdown ───────────────────────────────────────────
    @GetMapping("/export/queues")
    public ResponseEntity<byte[]> exportQueues(
            @RequestParam Long orgId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            Principal principal) {

        organisationService.findByIdForOwner(orgId, principal.getName());

        String csv = reportService.exportQueueCsv(orgId, from, to);
        return csvResponse(csv, "queue-report-" + from + "-to-" + to + ".csv");
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private ResponseEntity<byte[]> csvResponse(String csv, String filename) {
        byte[] bytes = csv.getBytes();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .contentLength(bytes.length)
                .body(bytes);
    }

    private String toJsonArray(List<String> items) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < items.size(); i++) {
            sb.append("\"").append(items.get(i).replace("\"", "\\\"")).append("\"");
            if (i < items.size() - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }
}
