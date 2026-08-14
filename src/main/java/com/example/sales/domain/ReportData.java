package com.example.sales.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record ReportData(
        LocalDate from,
        LocalDate to,
        LocalDateTime generatedAt,
        List<Sale> sales,
        SalesSummary summary
) {
    public String periodLabel() {
        return from + " - " + to;
    }
}
