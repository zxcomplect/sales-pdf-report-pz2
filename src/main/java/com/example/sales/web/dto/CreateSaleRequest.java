package com.example.sales.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateSaleRequest(
        @NotBlank(message = "Менеджер є обов'язковим")
        String manager,

        @NotBlank(message = "Товар є обов'язковим")
        String product,

        @NotNull(message = "Сума є обов'язковою")
        @DecimalMin(value = "0.01", message = "Сума має бути більшою за 0")
        BigDecimal amount,

        @NotNull(message = "Дата є обов'язковою")
        LocalDate date,

        @NotBlank(message = "Регіон є обов'язковим")
        String region
) {
}
