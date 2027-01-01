package com.sarthak.orders;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/** Read model: total units sold per product. */
@Entity
public class ProductSales {

    @Id
    private String product;
    private long unitsSold;

    protected ProductSales() {
    }

    public ProductSales(String product) {
        this.product = product;
    }

    public void add(int quantity) {
        this.unitsSold += quantity;
    }

    public String getProduct() {
        return product;
    }

    public long getUnitsSold() {
        return unitsSold;
    }
}
