package com.example.sales.port;

import com.example.sales.domain.Sale;
import com.example.sales.domain.SalesSummary;

import java.util.List;

public interface SummaryCalculator {
    SalesSummary calculate(List<Sale> sales);
}
