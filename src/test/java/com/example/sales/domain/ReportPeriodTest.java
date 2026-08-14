package com.example.sales.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReportPeriodTest {
    @Test
    void shouldCreatePeriodFromMonth() {
        ReportPeriod period = ReportPeriod.ofMonth(YearMonth.of(2026, 9));

        assertThat(period.from()).isEqualTo(LocalDate.of(2026, 9, 1));
        assertThat(period.to()).isEqualTo(LocalDate.of(2026, 9, 30));
    }

    @Test
    void shouldRejectInvalidPeriod() {
        assertThatThrownBy(() -> new ReportPeriod(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 9, 1)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
