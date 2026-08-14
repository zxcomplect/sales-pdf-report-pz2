package com.example.sales.adapter.report;

import com.example.sales.domain.ManagerTotal;
import com.example.sales.domain.Sale;
import com.example.sales.domain.SalesSummary;
import com.example.sales.port.SummaryCalculator;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DefaultSummaryCalculator implements SummaryCalculator {
    @Override
    public SalesSummary calculate(List<Sale> sales) {
        BigDecimal total = sales.stream()
                .map(Sale::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, BigDecimal> byRegion = groupAndSortByTotal(sales, Sale::region);
        Map<String, BigDecimal> byManager = groupAndSortByTotal(sales, Sale::manager);

        List<ManagerTotal> topManagers = byManager.entrySet().stream()
                .map(entry -> new ManagerTotal(entry.getKey(), entry.getValue()))
                .toList();

        return new SalesSummary(total, byRegion, byManager, topManagers);
    }

    private Map<String, BigDecimal> groupAndSortByTotal(List<Sale> sales, java.util.function.Function<Sale, String> classifier) {
        return sales.stream()
                .collect(Collectors.groupingBy(classifier, Collectors.mapping(Sale::amount,
                        Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))))
                .entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (left, right) -> left,
                        LinkedHashMap::new
                ));
    }
}
