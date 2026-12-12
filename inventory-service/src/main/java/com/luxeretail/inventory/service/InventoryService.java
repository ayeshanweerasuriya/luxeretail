
package com.luxeretail.inventory.service;

import com.luxeretail.inventory.model.Inventory;
import com.luxeretail.inventory.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional(readOnly = true)
    public Inventory getInventory(Long productId) {
        return inventoryRepository.findById(productId)
                .orElse(null);
    }

    @Transactional
    public Inventory reserveStock(Long productId, int quantity) {

        validateQuantity(quantity);

        Inventory inventory = inventoryRepository
                .findByProductIdForUpdate(productId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Product inventory not found"));

        if (inventory.getAvailableQuantity() < quantity) {
            throw new IllegalStateException(
                    "Insufficient stock available");
        }

        inventory.setAvailableQuantity(
                inventory.getAvailableQuantity() - quantity);

        inventory.setReservedQuantity(
                inventory.getReservedQuantity() + quantity);

        return inventory;
    }

    @Transactional
    public Inventory releaseStock(Long productId, int quantity) {

        validateQuantity(quantity);

        Inventory inventory = inventoryRepository
                .findByProductIdForUpdate(productId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Product inventory not found"));

        if (inventory.getReservedQuantity() < quantity) {
            throw new IllegalStateException(
                    "Insufficient reserved stock");
        }

        inventory.setAvailableQuantity(
                inventory.getAvailableQuantity() + quantity);

        inventory.setReservedQuantity(
                inventory.getReservedQuantity() - quantity);

        return inventory;
    }

    @Transactional
    public Inventory createInventory(Long productId, int initialQuantity) {

        if (productId == null || productId <= 0) {
            throw new IllegalArgumentException(
                    "Product ID must be greater than zero");
        }

        if (initialQuantity < 0) {
            throw new IllegalArgumentException(
                    "Initial quantity cannot be negative");
        }

        if (inventoryRepository.existsById(productId)) {
            throw new IllegalStateException(
                    "Inventory already exists for this product");
        }

        Inventory inventory = new Inventory(
                productId,
                initialQuantity,
                0
        );

        return inventoryRepository.save(inventory);
    }

    private void validateQuantity(int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero");
        }
    }
}
