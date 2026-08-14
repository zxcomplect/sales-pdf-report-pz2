package com.example.sales.application;

import com.example.sales.domain.ReportPeriod;
import com.example.sales.port.SalesReportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.YearMonth;
import java.util.List;

@Component
public class ScheduledReportJob {
    private static final Logger log = LoggerFactory.getLogger(ScheduledReportJob.class);

    private final SalesReportService salesReportService;

    public ScheduledReportJob(SalesReportService salesReportService) {
        this.salesReportService = salesReportService;
    }

    @Scheduled(cron = "${app.report.monthly-cron:0 0 8 1 * *}")
    public void sendMonthlyReport() {
        YearMonth previousMonth = YearMonth.now().minusMonths(1);
        ReportPeriod period = ReportPeriod.ofMonth(previousMonth);
        try {
            log.info("Початок щомісячної розсилки PDF-звіту за {}", previousMonth);
            salesReportService.sendPdfReport(period, List.of());
            log.info("Щомісячний PDF-звіт успішно надіслано");
        } catch (RuntimeException error) {
            log.error("Помилка під час щомісячної email-розсилки PDF-звіту", error);
        }
    }
}
