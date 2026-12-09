package com.example.erp;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Sale {                          // SALES
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long productId;
    private String productName;
    private int quantity;
    private double totalAmount;
    private LocalDate saleDate;

    public Sale() { }
    public Sale(Long productId, String productName, int quantity, double totalAmount, LocalDate saleDate) {
        this.productId = productId; this.productName = productName;
        this.quantity = quantity; this.totalAmount = totalAmount; this.saleDate = saleDate;
    }

    public Long getId() { return id; }
    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public double getTotalAmount() { return totalAmount; }
    public LocalDate getSaleDate() { return saleDate; }
}
