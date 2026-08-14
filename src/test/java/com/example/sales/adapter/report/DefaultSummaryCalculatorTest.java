package com.example.sales.adapter.report;

import com.example.sales.domain.Sale;
import com.example.sales.domain.SalesSummary;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DefaultSummaryCalculatorTest {
    private final DefaultSummaryCalculator calculator = new DefaultSummaryCalculator();

    @Test
    void shouldCalculateTotalByRegionAndManager() {
        List<Sale> sales = List.of(
                new Sale(1L, "Іваненко Іван", "Ноутбук", new BigDecimal("100.00"), LocalDate.of(2026, 9, 1), "Київ"),
                new Sale(2L, "Петренко Петро", "Монітор", new BigDecimal("250.50"), LocalDate.of(2026, 9, 2), "Львів"),
                new Sale(3L, "Іваненко Іван", "Сервер", new BigDecimal("300.00"), LocalDate.of(2026, 9, 3), "Київ")
        );

        SalesSummary summary = calculator.calculate(sales);

        assertThat(summary.totalAmount()).isEqualByComparingTo("650.50");
        assertThat(summary.totalByRegion().get("Київ")).isEqualByComparingTo("400.00");
        assertThat(summary.totalByRegion().get("Львів")).isEqualByComparingTo("250.50");
        assertThat(summary.totalByManager().get("Іваненко Іван")).isEqualByComparingTo("400.00");
        assertThat(summary.topManagers()).first().satisfies(managerTotal -> {
            assertThat(managerTotal.manager()).isEqualTo("Іваненко Іван");
            assertThat(managerTotal.total()).isEqualByComparingTo("400.00");
        });
    }

    @Test
    void shouldHandleEmptySalesList() {
        SalesSummary summary = calculator.calculate(List.of());

        assertThat(summary.totalAmount()).isEqualByComparingTo("0");
        assertThat(summary.totalByRegion()).isEmpty();
        assertThat(summary.totalByManager()).isEmpty();
        assertThat(summary.topManagers()).isEmpty();
    }
}
