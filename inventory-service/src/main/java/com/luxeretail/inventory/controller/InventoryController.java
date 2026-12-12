
package com.luxeretail.inventory.controller;

import com.luxeretail.inventory.dto.InventoryCreateRequest;
import com.luxeretail.inventory.dto.StockRequest;
import com.luxeretail.inventory.model.Inventory;
import com.luxeretail.inventory.service.InventoryService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // Check product inventory
    @GetMapping("/{productId}")
    public ResponseEntity<Inventory> getInventory(
            @PathVariable Long productId) {

        Inventory result =
                inventoryService.getInventory(productId);

        if (result == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(result);
    }

    // Reserve product stock
    @PostMapping("/reserve")
    public ResponseEntity<?> reserveStock(
            @RequestBody StockRequest request) {

        try {
            Inventory result = inventoryService.reserveStock(
                    request.getProductId(),
                    request.getQuantity()
            );

            return ResponseEntity.ok(result);

        } catch (NoSuchElementException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (IllegalStateException e) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    // Release reserved product stock
    @PostMapping("/release")
    public ResponseEntity<?> releaseStock(
            @RequestBody StockRequest request) {

        try {
            Inventory result = inventoryService.releaseStock(
                    request.getProductId(),
                    request.getQuantity()
            );

            return ResponseEntity.ok(result);

        } catch (NoSuchElementException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (IllegalStateException e) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    // Create product inventory
    @PostMapping
    public ResponseEntity<?> createInventory(
            @RequestBody InventoryCreateRequest request) {

        try {
            Inventory result = inventoryService.createInventory(
                    request.getProductId(),
                    request.getInitialQuantity()
            );

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(result);

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (IllegalStateException e) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }
}
