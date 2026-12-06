package com.stockroom.inventory.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;

@Entity
@Table(name = "products", uniqueConstraints = @UniqueConstraint(columnNames = "sku"))
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String sku;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(nullable = false, length = 60)
    private String location;

    @Column(nullable = false)
    private int onHand;

    @Column(nullable = false)
    private int reorderLevel;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    protected Product() {
    }

    public Product(String sku, String name, String category, String location, int onHand,
                   int reorderLevel, BigDecimal unitPrice) {
        this.sku = sku.trim().toUpperCase();
        this.name = name.trim();
        this.category = category.trim();
        this.location = location.trim();
        this.onHand = onHand;
        this.reorderLevel = reorderLevel;
        this.unitPrice = unitPrice;
    }

    public Long getId() { return id; }
    public String getSku() { return sku; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getLocation() { return location; }
    public int getOnHand() { return onHand; }
    public int getReorderLevel() { return reorderLevel; }
    public BigDecimal getUnitPrice() { return unitPrice; }

    public void adjustStock(int amount) {
        onHand += amount;
    }
}
