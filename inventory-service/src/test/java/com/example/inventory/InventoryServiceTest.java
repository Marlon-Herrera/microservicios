package com.example.inventory;

import com.example.inventory.client.ProductsClient;
import com.example.inventory.domain.Inventory;
import com.example.inventory.domain.InventoryRepository;
import com.example.inventory.service.InventoryService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class InventoryServiceTest {
    @Test
    void purchaseDecreasesStock(){
        InventoryRepository repo = mock(InventoryRepository.class);
        Inventory inv = new Inventory("p1", 10);
        when(repo.findById("p1")).thenReturn(Optional.of(inv));
        when(repo.save(any())).thenAnswer(a -> a.getArgument(0));
        InventoryService svc = new InventoryService(repo);
        Inventory result = svc.purchase("p1", 3);
        assertThat(result.getCantidad()).isEqualTo(7);
    }
}
