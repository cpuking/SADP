package com.example.erp;

import java.time.LocalDate;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SaleService {

    private final ProductRepository products;
    private final SaleRepository sales;

    public SaleService(ProductRepository products, SaleRepository sales) {
        this.products = products;
        this.sales = sales;
    }

    // One transaction: reduce stock + record sale (both succeed or both roll back)
    @Transactional
    public Sale sell(Long productId, int quantity) {
        if (quantity <= 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be positive");

        Product p = products.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        if (p.getQuantity() < quantity)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Insufficient stock. Available: " + p.getQuantity());

        p.setQuantity(p.getQuantity() - quantity);
        products.save(p);

        double total = p.getPrice() * quantity;
        return sales.save(new Sale(p.getId(), p.getName(), quantity, total, LocalDate.now()));
    }
}
