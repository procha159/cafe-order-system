CREATE TABLE orders (
    id            UUID PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    item          VARCHAR(100) NOT NULL,
    quantity      INTEGER      NOT NULL CHECK (quantity > 0),
    status        VARCHAR(20)  NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL
);
