package com.example.erp;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/finance")
public class FinanceController {

    public record FinanceSummary(double totalRevenue, int numberOfSales, double inventoryValue) { }

    private final ProductRepository products;
    private final SaleRepository sales;

    public FinanceController(ProductRepository products, SaleRepository sales) {
        this.products = products;
        this.sales = sales;
    }

    @GetMapping("/summary")
    public FinanceSummary summary() {
        double revenue = sales.findAll().stream().mapToDouble(Sale::getTotalAmount).sum();
        int count = (int) sales.count();
        double stockValue = products.findAll().stream()
                .mapToDouble(p -> p.getPrice() * p.getQuantity()).sum();
        return new FinanceSummary(revenue, count, stockValue);
    }
}
