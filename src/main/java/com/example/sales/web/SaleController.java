package com.example.sales.web;

import com.example.sales.domain.Sale;
import com.example.sales.port.SaleRepository;
import com.example.sales.web.dto.CreateSaleRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/sales")
@Validated
public class SaleController {
    private final SaleRepository saleRepository;

    public SaleController(SaleRepository saleRepository) {
        this.saleRepository = saleRepository;
    }

    @PostMapping
    public ResponseEntity<Sale> create(@Valid @RequestBody CreateSaleRequest request) {
        Sale saved = saleRepository.save(new Sale(
                null,
                request.manager(),
                request.product(),
                request.amount(),
                request.date(),
                request.region()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public List<Sale> findAll(
            @RequestParam(required = false) String region,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return saleRepository.findByFilters(
                Optional.ofNullable(region).filter(value -> !value.isBlank()),
                Optional.ofNullable(from),
                Optional.ofNullable(to)
        );
    }
}
