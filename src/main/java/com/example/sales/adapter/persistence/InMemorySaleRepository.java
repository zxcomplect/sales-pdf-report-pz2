package com.example.sales.adapter.persistence;

import com.example.sales.domain.Sale;
import com.example.sales.port.SaleRepository;
import org.springframework.stereotype.Repository;

import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemorySaleRepository implements SaleRepository {
    private final ConcurrentHashMap<Long, Sale> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public Sale save(Sale sale) {
        long id = sequence.incrementAndGet();
        Sale saved = new Sale(
                id,
                normalize(sale.manager()),
                normalize(sale.product()),
                sale.amount().setScale(2, RoundingMode.HALF_UP),
                sale.date(),
                normalize(sale.region())
        );
        storage.put(id, saved);
        return saved;
    }

    @Override
    public List<Sale> findAll() {
        return storage.values().stream()
                .sorted(Comparator.comparing(Sale::date).thenComparing(Sale::id))
                .toList();
    }

    @Override
    public List<Sale> findByFilters(Optional<String> region, Optional<LocalDate> from, Optional<LocalDate> to) {
        return storage.values().stream()
                .filter(sale -> region.map(value -> sale.region().equalsIgnoreCase(value.trim())).orElse(true))
                .filter(sale -> from.map(value -> !sale.date().isBefore(value)).orElse(true))
                .filter(sale -> to.map(value -> !sale.date().isAfter(value)).orElse(true))
                .sorted(Comparator.comparing(Sale::date).thenComparing(Sale::id))
                .toList();
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().replaceAll("\\s+", " ");
    }
}
