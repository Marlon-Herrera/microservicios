package com.example.products.service;

import com.example.products.domain.Product;
import com.example.products.domain.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductService {
    private final ProductRepository repo;

    public ProductService(ProductRepository repo) { this.repo = repo; }

    public Product create(Product p) { return repo.save(p); }

    public Product get(String id) { return repo.findById(id).orElseThrow(() -> new NotFound("Producto no encontrado")); }

    public Product update(String id, String nombre, java.math.BigDecimal precio) {
        Product p = get(id);
        if (nombre != null) p.setNombre(nombre);
        if (precio != null) p.setPrecio(precio);
        return repo.save(p);
    }

    public void delete(String id) { repo.delete(get(id)); }

    public List<Product> list(int page, int size) {
        return repo.findAll(org.springframework.data.domain.PageRequest.of(page, size)).getContent();
    }

    public long count() { return repo.count(); }

    public static class NotFound extends RuntimeException {
        public NotFound(String msg) { super(msg); }
    }
}
