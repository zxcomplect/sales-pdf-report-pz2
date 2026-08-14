package com.example.sales.adapter.report;

import com.example.sales.config.ReportProperties;
import com.example.sales.domain.ReportData;
import com.example.sales.domain.Sale;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.DefaultResourceLoader;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OpenPdfReportGeneratorTest {
    @Test
    void shouldGenerateNonEmptyPdfWithSalesData() {
        DefaultSummaryCalculator calculator = new DefaultSummaryCalculator();
        ReportProperties properties = new ReportProperties();
        OpenPdfFontProvider fontProvider = new OpenPdfFontProvider(properties, new DefaultResourceLoader());
        OpenPdfReportGenerator generator = new OpenPdfReportGenerator(fontProvider);

        List<Sale> sales = List.of(
                new Sale(1L, "Іваненко Іван", "Ноутбук", new BigDecimal("42000.50"), LocalDate.of(2026, 9, 3), "Київ"),
                new Sale(2L, "Петренко Петро", "Монітор", new BigDecimal("9500.00"), LocalDate.of(2026, 9, 5), "Львів")
        );

        ReportData data = new ReportData(
                LocalDate.of(2026, 9, 1),
                LocalDate.of(2026, 9, 30),
                LocalDateTime.of(2026, 9, 30, 12, 0),
                sales,
                calculator.calculate(sales)
        );

        byte[] pdf = generator.generate(data);

        assertThat(pdf).isNotEmpty();
        assertThat(pdf.length).isGreaterThan(1000);
        assertThat(new String(pdf, 0, 4)).isEqualTo("%PDF");
    }

    @Test
    void shouldGenerateNonEmptyPdfForEmptySalesList() {
        DefaultSummaryCalculator calculator = new DefaultSummaryCalculator();
        ReportProperties properties = new ReportProperties();
        OpenPdfFontProvider fontProvider = new OpenPdfFontProvider(properties, new DefaultResourceLoader());
        OpenPdfReportGenerator generator = new OpenPdfReportGenerator(fontProvider);

        ReportData data = new ReportData(
                LocalDate.of(2026, 9, 1),
                LocalDate.of(2026, 9, 30),
                LocalDateTime.of(2026, 9, 30, 12, 0),
                List.of(),
                calculator.calculate(List.of())
        );

        byte[] pdf = generator.generate(data);

        assertThat(pdf).isNotEmpty();
        assertThat(new String(pdf, 0, 4)).isEqualTo("%PDF");
    }
}
