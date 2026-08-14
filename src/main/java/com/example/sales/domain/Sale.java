package com.example.sales.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Sale(
        Long id,
        String manager,
        String product,
        BigDecimal amount,
        LocalDate date,
        String region
) {
}
