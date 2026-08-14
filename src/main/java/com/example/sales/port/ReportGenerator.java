package com.example.sales.port;

import com.example.sales.domain.ReportData;

public interface ReportGenerator {
    byte[] generate(ReportData reportData);
}
