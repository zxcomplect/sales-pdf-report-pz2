package com.example.sales.application;

import com.example.sales.config.ReportProperties;
import com.example.sales.domain.Sale;
import com.example.sales.port.SaleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class DemoDataLoader implements CommandLineRunner {
    private final SaleRepository saleRepository;
    private final ReportProperties reportProperties;

    public DemoDataLoader(SaleRepository saleRepository, ReportProperties reportProperties) {
        this.saleRepository = saleRepository;
        this.reportProperties = reportProperties;
    }

    @Override
    public void run(String... args) {
        if (!reportProperties.isPreloadDemoData() || !saleRepository.findAll().isEmpty()) {
            return;
        }

        saleRepository.save(new Sale(null, "Іваненко Іван", "Ноутбук Lenovo", new BigDecimal("42000.50"), LocalDate.of(2026, 9, 3), "Київ"));
        saleRepository.save(new Sale(null, "Петренко Петро", "Монітор Samsung", new BigDecimal("9500.00"), LocalDate.of(2026, 9, 5), "Львів"));
        saleRepository.save(new Sale(null, "Коваленко Олена", "Принтер Canon", new BigDecimal("7200.75"), LocalDate.of(2026, 9, 7), "Одеса"));
        saleRepository.save(new Sale(null, "Іваненко Іван", "Сервер Dell", new BigDecimal("85000.00"), LocalDate.of(2026, 9, 12), "Київ"));
        saleRepository.save(new Sale(null, "Шевченко Дмитро", "Маршрутизатор Cisco", new BigDecimal("15500.00"), LocalDate.of(2026, 9, 15), "Дніпро"));
        saleRepository.save(new Sale(null, "Петренко Петро", "Комутатор TP-Link", new BigDecimal("3800.40"), LocalDate.of(2026, 9, 20), "Львів"));
        saleRepository.save(new Sale(null, "Коваленко Олена", "Сканер Epson", new BigDecimal("6100.25"), LocalDate.of(2026, 9, 25), "Одеса"));
    }
}
