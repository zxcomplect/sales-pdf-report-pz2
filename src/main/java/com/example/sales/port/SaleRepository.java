package com.example.sales.port;

import com.example.sales.domain.Sale;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SaleRepository {
    Sale save(Sale sale);

    List<Sale> findAll();

    List<Sale> findByFilters(Optional<String> region, Optional<LocalDate> from, Optional<LocalDate> to);
}
