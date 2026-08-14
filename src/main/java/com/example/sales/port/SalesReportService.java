package com.example.sales.port;

import com.example.sales.domain.ReportData;
import com.example.sales.domain.ReportPeriod;

import java.util.List;

public interface SalesReportService {
    ReportData buildReportData(ReportPeriod period);

    byte[] generatePdf(ReportPeriod period);

    byte[] generateExcel(ReportPeriod period);

    void sendPdfReport(ReportPeriod period, List<String> recipientsOverride);
}
