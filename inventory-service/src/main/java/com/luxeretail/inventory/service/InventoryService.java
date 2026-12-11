
package com.luxeretail.inventory.service;

import com.luxeretail.inventory.model.Inventory;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

import java.util.NoSuchElementException;

@Service
public class InventoryService {

    private final ConcurrentHashMap<Long, Inventory> inventory =
            new ConcurrentHashMap<>();

    public InventoryService() {

        // Temporary sample inventory for local development.
        inventory.put(1L, new Inventory(1L, 10, 0));
        inventory.put(2L, new Inventory(2L, 25, 0));
    }

    public Inventory getInventory(Long productId) {

        return inventory.get(productId);
    }

    public Inventory reserveStock(Long productId, int quantity) {

        validateQuantity(quantity);

        return inventory.compute(productId, (id, current) -> {

            if (current == null) {
                throw new NoSuchElementException(
                        "Product inventory not found");
            }

            if (current.getAvailableQuantity() < quantity) {
                throw new IllegalStateException(
                        "Insufficient stock available");
            }

            return new Inventory(
                    id,
                    current.getAvailableQuantity() - quantity,
                    current.getReservedQuantity() + quantity
            );
        });
    }

    public Inventory releaseStock(Long productId, int quantity) {

        validateQuantity(quantity);

        return inventory.compute(productId, (id, current) -> {

            if (current == null) {
                throw new NoSuchElementException(
                        "Product inventory not found");
            }

            if (current.getReservedQuantity() < quantity) {
                throw new IllegalStateException(
                        "Insufficient reserved stock");
            }

            return new Inventory(
                    id,
                    current.getAvailableQuantity() + quantity,
                    current.getReservedQuantity() - quantity
            );
        });
    }

    private void validateQuantity(int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero");
        }
    }
}
