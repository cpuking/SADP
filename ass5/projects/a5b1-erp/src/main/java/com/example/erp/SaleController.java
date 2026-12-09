package com.example.erp;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sales")
public class SaleController {

    public record SaleRequest(Long productId, int quantity) { }

    private final SaleService service;
    private final SaleRepository sales;

    public SaleController(SaleService service, SaleRepository sales) {
        this.service = service;
        this.sales = sales;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Sale sell(@RequestBody SaleRequest req) {
        return service.sell(req.productId(), req.quantity());
    }

    @GetMapping
    public List<Sale> all() { return sales.findAll(); }
}
