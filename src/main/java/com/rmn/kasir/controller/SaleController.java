package com.rmn.kasir.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rmn.kasir.dto.CreateSaleRequest;
import com.rmn.kasir.dto.SaleResponse;
import com.rmn.kasir.dto.SaleSummaryResponse;
import com.rmn.kasir.service.SaleService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/sales")
public class SaleController {

    private final SaleService saleService;

    public SaleController(SaleService saleService) {
        this.saleService = saleService;
    }

    // POST /api/sales (semua item dalam satu transaksi)
    @PostMapping
    public ResponseEntity<SaleResponse> create(@Valid @RequestBody CreateSaleRequest request,
                                               Authentication authentication) {
        SaleResponse response = saleService.create(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET /api/sales?from=YYYY-MM-DD&to=YYYY-MM-DD (filter tanggal opsional)
    @GetMapping
    public List<SaleResponse> list(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return saleService.list(from, to);
    }

    // GET /api/sales/summary?date=YYYY-MM-DD (default hari ini)
    @GetMapping("/summary")
    public SaleSummaryResponse summary(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return saleService.summary(date);
    }

    // GET /api/sales/{receiptNumber}
    @GetMapping("/{receiptNumber}")
    public SaleResponse get(@PathVariable String receiptNumber) {
        return saleService.get(receiptNumber);
    }
}
