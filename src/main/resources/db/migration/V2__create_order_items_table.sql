-- V2: Create order_items table
CREATE TABLE order_items (
    id BIGSERIAL PRIMARY KEY,
    order_id UUID NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    product_id VARCHAR(100) NOT NULL,
    product_name VARCHAR(255) NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    unit_price DECIMAL(19,2) NOT NULL CHECK (unit_price >= 0),
    subtotal DECIMAL(19,2) NOT NULL CHECK (subtotal >= 0),

    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE order_items IS 'Order line items belonging to an order';
COMMENT ON COLUMN order_items.order_id IS 'Foreign key to parent order';
COMMENT ON COLUMN order_items.product_id IS 'Reference to product catalog';
COMMENT ON COLUMN order_items.subtotal IS 'Calculated as quantity * unit_price';
