package com.example.inventory.web;

import com.example.inventory.client.ProductsClient;
import com.example.inventory.domain.Inventory;
import com.example.inventory.jsonapi.*;
import com.example.inventory.service.InventoryService;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping
public class InventoryController {
    private final InventoryService svc;
    private final ProductsClient productsClient;

    public InventoryController(InventoryService svc, ProductsClient client) {
        this.svc = svc; this.productsClient = client;
    }

    @GetMapping("/inventory/{productId}")
    public SingleResponse getInventory(@PathVariable String productId) {
        // valida que el producto exista
        productsClient.getProductById(productId);
        Inventory inv = svc.getOrCreate(productId);
        Map<String, Object> attrs = new HashMap<>();
        attrs.put("product_id", inv.getProductId());
        attrs.put("cantidad", inv.getCantidad());
        return new SingleResponse(new ResourceObject("inventories", inv.getProductId(), attrs));
    }

    @PostMapping("/inventory/{productId}/set")
    public SingleResponse setInventory(@PathVariable String productId, @RequestParam @Min(0) int cantidad) {
        productsClient.getProductById(productId);
        Inventory inv = svc.setQuantity(productId, cantidad);
        Map<String, Object> attrs = new HashMap<>();
        attrs.put("product_id", inv.getProductId());
        attrs.put("cantidad", inv.getCantidad());
        return new SingleResponse(new ResourceObject("inventories", inv.getProductId(), attrs));
    }

    @PostMapping("/inventory/{productId}/purchase")
    public ResponseEntity<SingleResponse> purchase(@PathVariable String productId, @RequestParam @Min(1) int quantity) {
        productsClient.getProductById(productId);
        Inventory inv = svc.purchase(productId, quantity);
        Map<String, Object> attrs = new HashMap<>();
        attrs.put("product_id", inv.getProductId());
        attrs.put("cantidad", inv.getCantidad());
        return ResponseEntity.status(HttpStatus.OK).body(new SingleResponse(new ResourceObject("inventories", inv.getProductId(), attrs)));
    }
}
