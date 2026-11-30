CREATE TABLE orders
(
    id            BIGINT         NOT NULL AUTO_INCREMENT,
    customer_name VARCHAR(255)   NOT NULL,
    total_amount  DECIMAL(12, 2) NOT NULL,
    status        VARCHAR(20)    NOT NULL,
    created_at    DATETIME(6)     NOT NULL,
    updated_at    DATETIME(6)     NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_orders_status
        CHECK (status IN ('PENDING', 'PAID', 'SHIPPED', 'DELIVERED', 'CANCELLED'))
);

CREATE INDEX idx_orders_status ON orders (status);