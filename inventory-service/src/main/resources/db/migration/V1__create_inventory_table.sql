
CREATE TABLE inventory (
    product_id BIGINT PRIMARY KEY,

    available_quantity INTEGER NOT NULL,
    reserved_quantity INTEGER NOT NULL,

    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT chk_inventory_available_quantity_non_negative
        CHECK (available_quantity >= 0),

    CONSTRAINT chk_inventory_reserved_quantity_non_negative
        CHECK (reserved_quantity >= 0)
);
