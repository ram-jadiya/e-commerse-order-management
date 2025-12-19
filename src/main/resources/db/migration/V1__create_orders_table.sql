-- V1: Create orders table
CREATE TABLE orders (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_number VARCHAR(50) NOT NULL UNIQUE,
    customer_id VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    -- Pricing
    subtotal DECIMAL(19,2) NOT NULL DEFAULT 0,
    tax DECIMAL(19,2) NOT NULL DEFAULT 0,
    shipping_cost DECIMAL(19,2) NOT NULL DEFAULT 0,
    total DECIMAL(19,2) NOT NULL DEFAULT 0,

    -- Embedded Address
    shipping_street VARCHAR(255),
    shipping_city VARCHAR(100),
    shipping_state VARCHAR(100),
    shipping_postal_code VARCHAR(20),
    shipping_country VARCHAR(100),

    -- Payment
    payment_method VARCHAR(50),

    -- Audit fields
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),

    -- Optimistic locking
    version INTEGER NOT NULL DEFAULT 0,

    -- Lifecycle timestamps
    confirmed_at TIMESTAMP WITH TIME ZONE,
    shipped_at TIMESTAMP WITH TIME ZONE,
    delivered_at TIMESTAMP WITH TIME ZONE,
    cancelled_at TIMESTAMP WITH TIME ZONE,

    CONSTRAINT chk_order_status CHECK (status IN ('PENDING', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED'))
);

COMMENT ON TABLE orders IS 'Order aggregate root storing order header information';
COMMENT ON COLUMN orders.order_number IS 'Human-readable unique order identifier';
COMMENT ON COLUMN orders.customer_id IS 'Reference to customer placing the order';
COMMENT ON COLUMN orders.status IS 'Current order lifecycle status';
