package com.example.sales.port;

import com.example.sales.domain.ReportData;

public interface ExcelReportGenerator {
    byte[] generate(ReportData reportData);
}
