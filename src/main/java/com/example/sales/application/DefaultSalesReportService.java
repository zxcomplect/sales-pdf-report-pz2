package com.example.sales.application;

import com.example.sales.config.ReportProperties;
import com.example.sales.domain.ReportData;
import com.example.sales.domain.ReportPeriod;
import com.example.sales.domain.Sale;
import com.example.sales.domain.SalesSummary;
import com.example.sales.port.ExcelReportGenerator;
import com.example.sales.port.ReportGenerator;
import com.example.sales.port.ReportSender;
import com.example.sales.port.SaleRepository;
import com.example.sales.port.SalesReportService;
import com.example.sales.port.SummaryCalculator;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class DefaultSalesReportService implements SalesReportService {
    private final SaleRepository saleRepository;
    private final SummaryCalculator summaryCalculator;
    private final ReportGenerator reportGenerator;
    private final ExcelReportGenerator excelReportGenerator;
    private final ReportSender reportSender;
    private final ReportProperties reportProperties;

    public DefaultSalesReportService(SaleRepository saleRepository,
                                     SummaryCalculator summaryCalculator,
                                     ReportGenerator reportGenerator,
                                     ExcelReportGenerator excelReportGenerator,
                                     ReportSender reportSender,
                                     ReportProperties reportProperties) {
        this.saleRepository = saleRepository;
        this.summaryCalculator = summaryCalculator;
        this.reportGenerator = reportGenerator;
        this.excelReportGenerator = excelReportGenerator;
        this.reportSender = reportSender;
        this.reportProperties = reportProperties;
    }

    @Override
    public ReportData buildReportData(ReportPeriod period) {
        List<Sale> sales = saleRepository.findByFilters(
                java.util.Optional.empty(),
                java.util.Optional.of(period.from()),
                java.util.Optional.of(period.to())
        );
        SalesSummary summary = summaryCalculator.calculate(sales);
        return new ReportData(period.from(), period.to(), LocalDateTime.now(), sales, summary);
    }

    @Override
    public byte[] generatePdf(ReportPeriod period) {
        return reportGenerator.generate(buildReportData(period));
    }

    @Override
    public byte[] generateExcel(ReportPeriod period) {
        return excelReportGenerator.generate(buildReportData(period));
    }

    @Override
    public void sendPdfReport(ReportPeriod period, List<String> recipientsOverride) {
        ReportData reportData = buildReportData(period);
        byte[] pdfBytes = reportGenerator.generate(reportData);
        List<String> recipients = recipientsOverride == null || recipientsOverride.isEmpty()
                ? normalizeRecipients(reportProperties.getRecipients())
                : normalizeRecipients(recipientsOverride);

        reportSender.sendPdfReport(
                "Звіт про продажі за період " + reportData.periodLabel(),
                "У вкладенні знаходиться PDF-звіт про продажі за період " + reportData.periodLabel() + ".",
                pdfBytes,
                "sales-report-" + reportData.from() + "_" + reportData.to() + ".pdf",
                recipients
        );
    }

    private List<String> normalizeRecipients(List<String> rawRecipients) {
        if (rawRecipients == null) {
            return List.of();
        }
        return rawRecipients.stream()
                .flatMap(value -> Arrays.stream(value.split(",")))
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .toList();
    }
}
