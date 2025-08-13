CREATE TABLE product
(
    GUID        UUID PRIMARY KEY                     DEFAULT gen_random_uuid(),
    summary     VARCHAR(100)                NOT NULL,
    description TEXT,
    price       NUMERIC(10, 2)              NOT NULL,
    currency    VARCHAR(3)                  NOT NULL CHECK (char_length(currency) = 3),
    duration    SMALLINT                    NOT NULL,
    active      BOOLEAN                     NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT now(),
    updated_at  TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT now()
);

CREATE TABLE discount
(
    GUID       UUID PRIMARY KEY                     DEFAULT gen_random_uuid(),
    productId  UUID,
    summary    VARCHAR(100)                NOT NULL,
    value      SMALLINT                    NOT NULL,
    from_date  TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT now(),
    until_date TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT now(),
    active     BOOLEAN                     NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT now(),

    CONSTRAINT fk_discount_product
        FOREIGN KEY (productId)
            REFERENCES product (GUID)
            ON DELETE CASCADE
);