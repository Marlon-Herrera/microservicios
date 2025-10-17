package com.example.products.web;

import com.example.products.domain.Product;
import com.example.products.jsonapi.*;
import com.example.products.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping
public class ProductController {
    private final ProductService svc;

    public ProductController(ProductService svc) { this.svc = svc; }

    // JSON:API create
    @PostMapping("/products")
    public ResponseEntity<SingleResponse> create(@RequestBody @Valid ProductInput body) {
        Product p = svc.create(new Product(body.nombre(), body.precio()));
        return ResponseEntity.status(HttpStatus.CREATED).body(toSingle(p));
    }

    @GetMapping("/products/{id}")
    public SingleResponse get(@PathVariable String id) {
        return toSingle(svc.get(id));
    }

    @PatchMapping("/products/{id}")
    public SingleResponse update(@PathVariable String id, @RequestBody Map<String, Object> payload) {
        Map<String, Object> attrs = (Map<String, Object>) payload.get("attributes");
        String nombre = attrs != null ? (String) attrs.get("nombre") : null;
        BigDecimal precio = attrs != null && attrs.get("precio") != null ? new BigDecimal(attrs.get("precio").toString()) : null;
        return toSingle(svc.update(id, nombre, precio));
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        svc.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/products")
    public ListResponse list(@RequestParam(name="page[number]", defaultValue = "0") int number,
                             @RequestParam(name="page[size]", defaultValue = "10") int size) {
        List<Product> items = svc.list(number, size);
        Map<String, Object> meta = new HashMap<>();
        meta.put("total", svc.count());
        meta.put("page", number);
        meta.put("size", size);
        return toList(items, meta);
    }

    // Endpoint interno protegido por API Key (para inventory-service)
    @GetMapping("/internal/products/{id}")
    public SingleResponse internalGet(@RequestHeader("X-API-KEY") String apiKey,
                                      @PathVariable String id,
                                      @Value("${internal.api.key}") String expectedKey) {
        if (!expectedKey.equals(apiKey)) {
            throw new Unauthorized("API key inválida");
        }
        return toSingle(svc.get(id));
    }

    private SingleResponse toSingle(Product p) {
        Map<String, Object> attrs = new HashMap<>();
        attrs.put("nombre", p.getNombre());
        attrs.put("precio", p.getPrecio());
        return new SingleResponse(new ResourceObject("products", p.getId(), attrs));
    }

    private ListResponse toList(List<Product> items, Map<String, Object> meta) {
        List<ResourceObject> data = items.stream().map(p -> {
            Map<String, Object> attrs = new HashMap<>();
            attrs.put("nombre", p.getNombre());
            attrs.put("precio", p.getPrecio());
            return new ResourceObject("products", p.getId(), attrs);
        }).toList();
        return new ListResponse(data, meta);
    }

    @ResponseStatus(code = HttpStatus.UNAUTHORIZED)
    static class Unauthorized extends RuntimeException { public Unauthorized(String m){super(m);}}
}
