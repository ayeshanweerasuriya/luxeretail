
package com.luxeretail.inventory.dto;

public class InventoryCreateRequest {

    private Long productId;
    private int initialQuantity;

    public InventoryCreateRequest() {
    }

    public InventoryCreateRequest(Long productId, int initialQuantity) {
        this.productId = productId;
        this.initialQuantity = initialQuantity;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public int getInitialQuantity() {
        return initialQuantity;
    }

    public void setInitialQuantity(int initialQuantity) {
        this.initialQuantity = initialQuantity;
    }
}
