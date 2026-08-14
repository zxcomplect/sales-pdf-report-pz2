package com.example.sales.adapter.persistence;

import com.example.sales.domain.Sale;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class InMemorySaleRepositoryTest {
    @Test
    void shouldSaveAndFilterSalesInMemory() {
        InMemorySaleRepository repository = new InMemorySaleRepository();
        repository.save(new Sale(null, " Іваненко Іван ", "Ноутбук", new BigDecimal("1000"), LocalDate.of(2026, 9, 10), " Київ "));
        repository.save(new Sale(null, "Петренко Петро", "Монітор", new BigDecimal("500"), LocalDate.of(2026, 10, 1), "Львів"));

        var result = repository.findByFilters(Optional.of("Київ"), Optional.of(LocalDate.of(2026, 9, 1)), Optional.of(LocalDate.of(2026, 9, 30)));

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().id()).isEqualTo(1L);
        assertThat(result.getFirst().region()).isEqualTo("Київ");
        assertThat(result.getFirst().amount()).isEqualByComparingTo("1000.00");
    }
}
