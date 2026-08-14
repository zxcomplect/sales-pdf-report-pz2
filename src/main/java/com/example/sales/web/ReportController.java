package com.example.sales.web;

import com.example.sales.domain.ReportPeriod;
import com.example.sales.port.SalesReportService;
import com.example.sales.web.error.BadRequestException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reports")
public class ReportController {
    private static final MediaType XLSX_MEDIA_TYPE = MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final SalesReportService salesReportService;

    public ReportController(SalesReportService salesReportService) {
        this.salesReportService = salesReportService;
    }

    @GetMapping(value = "/sales.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> pdf(
            @RequestParam(required = false) String month,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        ReportPeriod period = resolvePeriod(month, from, to);
        byte[] pdf = salesReportService.generatePdf(period);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline()
                        .filename("sales-report-" + period.from() + "_" + period.to() + ".pdf")
                        .build().toString())
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping(value = "/sales.xlsx", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public ResponseEntity<byte[]> excel(
            @RequestParam(required = false) String month,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        ReportPeriod period = resolvePeriod(month, from, to);
        byte[] xlsx = salesReportService.generateExcel(period);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("sales-report-" + period.from() + "_" + period.to() + ".xlsx")
                        .build().toString())
                .contentType(XLSX_MEDIA_TYPE)
                .body(xlsx);
    }

    @PostMapping("/send")
    public Map<String, String> send(
            @RequestParam(required = false) String month,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) List<String> recipients
    ) {
        ReportPeriod period = resolvePeriod(month, from, to);
        salesReportService.sendPdfReport(period, recipients);
        return Map.of(
                "status", "sent",
                "period", period.from() + " - " + period.to()
        );
    }

    private ReportPeriod resolvePeriod(String month, LocalDate from, LocalDate to) {
        boolean hasMonth = month != null && !month.isBlank();
        boolean hasFromOrTo = from != null || to != null;

        if (hasMonth && hasFromOrTo) {
            throw new BadRequestException("Використовуйте або month, або from/to, але не все разом");
        }

        if (hasMonth) {
            try {
                return ReportPeriod.ofMonth(YearMonth.parse(month.trim()));
            } catch (DateTimeParseException error) {
                throw new BadRequestException("Параметр month має бути у форматі yyyy-MM, наприклад 2026-09");
            }
        }

        if (from != null && to != null) {
            return new ReportPeriod(from, to);
        }

        if (hasFromOrTo) {
            throw new BadRequestException("Для довільного періоду потрібно передати і from, і to");
        }

        return ReportPeriod.ofMonth(YearMonth.now());
    }
}
