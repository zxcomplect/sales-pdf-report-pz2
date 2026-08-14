package com.example.sales.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record SalesSummary(
        BigDecimal totalAmount,
        Map<String, BigDecimal> totalByRegion,
        Map<String, BigDecimal> totalByManager,
        List<ManagerTotal> topManagers
) {
}
