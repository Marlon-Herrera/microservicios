package com.example.inventory.service;

import com.example.inventory.domain.Inventory;
import com.example.inventory.domain.InventoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class InventoryService {
    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);
    private final InventoryRepository repo;

    public InventoryService(InventoryRepository repo) { this.repo = repo; }

    public Inventory getOrCreate(String productId) {
        return repo.findById(productId).orElseGet(() -> repo.save(new Inventory(productId, 0)));
    }

    public Inventory setQuantity(String productId, int cantidad) {
        Inventory inv = getOrCreate(productId);
        inv.setCantidad(cantidad);
        Inventory saved = repo.save(inv);
        log.info("InventoryChanged productId={} cantidad={}", productId, cantidad);
        return saved;
    }

    public Inventory purchase(String productId, int quantity) {
        Inventory inv = getOrCreate(productId);
        if (quantity <= 0) throw new IllegalArgumentException("quantity debe ser > 0");
        if (inv.getCantidad() < quantity) throw new IllegalArgumentException("Stock insuficiente");
        inv.setCantidad(inv.getCantidad() - quantity);
        Inventory saved = repo.save(inv);
        log.info("InventoryChanged productId={} cantidad={}", productId, saved.getCantidad());
        return saved;
    }
}
