package com.example.inventory.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "inventories")
public class Inventory {
    @Id
    private String productId;
    private int cantidad;

    public Inventory(){}

    public Inventory(String productId, int cantidad) {
        this.productId = productId;
        this.cantidad = cantidad;
    }

    public String getProductId() { return productId; }
    public int getCantidad() { return cantidad; }
    public void setProductId(String productId) { this.productId = productId; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
}
