
package com.luxeretail.inventory.service;

import com.luxeretail.inventory.model.Inventory;
import com.luxeretail.inventory.repository.InventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @InjectMocks
    private InventoryService inventoryService;

    private Inventory inventory;

    @BeforeEach
    void setUp() {
        inventory = new Inventory(1L, 10, 0);
    }

    @Test
    void shouldGetExistingInventory() {

        when(inventoryRepository.findById(1L))
                .thenReturn(Optional.of(inventory));

        Inventory result = inventoryService.getInventory(1L);

        assertNotNull(result);
        assertEquals(1L, result.getProductId());
        assertEquals(10, result.getAvailableQuantity());
        assertEquals(0, result.getReservedQuantity());

        verify(inventoryRepository).findById(1L);
    }

    @Test
    void shouldReturnNullForUnknownProduct() {

        when(inventoryRepository.findById(999L))
                .thenReturn(Optional.empty());

        Inventory result = inventoryService.getInventory(999L);

        assertNull(result);
    }

    @Test
    void shouldReserveStockSuccessfully() {

        when(inventoryRepository.findByProductIdForUpdate(1L))
                .thenReturn(Optional.of(inventory));

        Inventory result = inventoryService.reserveStock(1L, 3);

        assertEquals(7, result.getAvailableQuantity());
        assertEquals(3, result.getReservedQuantity());

        verify(inventoryRepository)
                .findByProductIdForUpdate(1L);
    }

    @Test
    void shouldRejectReservationWhenStockIsInsufficient() {

        when(inventoryRepository.findByProductIdForUpdate(1L))
                .thenReturn(Optional.of(inventory));

        assertThrows(
                IllegalStateException.class,
                () -> inventoryService.reserveStock(1L, 15)
        );

        assertEquals(10, inventory.getAvailableQuantity());
        assertEquals(0, inventory.getReservedQuantity());
    }

    @Test
    void shouldRejectInvalidReservationQuantity() {

        assertThrows(
                IllegalArgumentException.class,
                () -> inventoryService.reserveStock(1L, 0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> inventoryService.reserveStock(1L, -5)
        );

        verifyNoInteractions(inventoryRepository);
    }

    @Test
    void shouldReleaseReservedStockSuccessfully() {

        inventory = new Inventory(1L, 7, 3);

        when(inventoryRepository.findByProductIdForUpdate(1L))
                .thenReturn(Optional.of(inventory));

        Inventory result = inventoryService.releaseStock(1L, 2);

        assertEquals(9, result.getAvailableQuantity());
        assertEquals(1, result.getReservedQuantity());
    }

    @Test
    void shouldRejectReleaseWhenReservedStockIsInsufficient() {

        inventory = new Inventory(1L, 8, 2);

        when(inventoryRepository.findByProductIdForUpdate(1L))
                .thenReturn(Optional.of(inventory));

        assertThrows(
                IllegalStateException.class,
                () -> inventoryService.releaseStock(1L, 5)
        );

        assertEquals(8, inventory.getAvailableQuantity());
        assertEquals(2, inventory.getReservedQuantity());
    }

    @Test
    void shouldRejectInvalidReleaseQuantity() {

        assertThrows(
                IllegalArgumentException.class,
                () -> inventoryService.releaseStock(1L, 0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> inventoryService.releaseStock(1L, -5)
        );

        verifyNoInteractions(inventoryRepository);
    }

    @Test
    void shouldRejectReservationForUnknownProduct() {

        when(inventoryRepository.findByProductIdForUpdate(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                NoSuchElementException.class,
                () -> inventoryService.reserveStock(999L, 2)
        );
    }

    @Test
    void shouldRejectReleaseForUnknownProduct() {

        when(inventoryRepository.findByProductIdForUpdate(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                NoSuchElementException.class,
                () -> inventoryService.releaseStock(999L, 2)
        );
    }


    @Test
    void shouldCreateInventorySuccessfully() {

        when(inventoryRepository.existsById(1L))
                .thenReturn(false);

        when(inventoryRepository.save(any(Inventory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Inventory result = inventoryService.createInventory(1L, 20);

        assertNotNull(result);
        assertEquals(1L, result.getProductId());
        assertEquals(20, result.getAvailableQuantity());
        assertEquals(0, result.getReservedQuantity());

        verify(inventoryRepository).existsById(1L);
        verify(inventoryRepository).save(any(Inventory.class));
    }

    @Test
    void shouldRejectInventoryCreationWithNullProductId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> inventoryService.createInventory(null, 20)
        );

        verifyNoInteractions(inventoryRepository);
    }

    @Test
    void shouldRejectInventoryCreationWithInvalidProductId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> inventoryService.createInventory(0L, 20)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> inventoryService.createInventory(-1L, 20)
        );

        verifyNoInteractions(inventoryRepository);
    }

    @Test
    void shouldRejectInventoryCreationWithNegativeQuantity() {

        assertThrows(
                IllegalArgumentException.class,
                () -> inventoryService.createInventory(1L, -5)
        );

        verifyNoInteractions(inventoryRepository);
    }

    @Test
    void shouldRejectDuplicateInventoryCreation() {

        when(inventoryRepository.existsById(1L))
                .thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> inventoryService.createInventory(1L, 20)
        );

        verify(inventoryRepository).existsById(1L);
        verify(inventoryRepository, never()).save(any(Inventory.class));
    }
}
