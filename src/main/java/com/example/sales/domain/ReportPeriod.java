package com.example.sales.domain;

import java.time.LocalDate;
import java.time.YearMonth;

public record ReportPeriod(LocalDate from, LocalDate to) {
    public static ReportPeriod ofMonth(YearMonth month) {
        return new ReportPeriod(month.atDay(1), month.atEndOfMonth());
    }

    public ReportPeriod {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Період звіту має містити from і to");
        }
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("Дата from не може бути пізніше to");
        }
    }
}
