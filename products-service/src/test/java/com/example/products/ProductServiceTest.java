package com.example.products;

import com.example.products.domain.Product;
import com.example.products.domain.ProductRepository;
import com.example.products.service.ProductService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class ProductServiceTest {
    @Test
    void createsProduct(){
        ProductRepository repo = Mockito.mock(ProductRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        ProductService svc = new ProductService(repo);
        Product created = svc.create(new Product("Teclado", new BigDecimal("99.99")));
        assertThat(created.getNombre()).isEqualTo("Teclado");
    }
}
