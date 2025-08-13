
CREATE TABLE IF NOT EXISTS discount
(
    GUID       UUID PRIMARY KEY                     DEFAULT gen_random_uuid(),
    productId  UUID,
    summary    VARCHAR(100)                NOT NULL,
    value      SMALLINT                    NOT NULL,
    from_date  TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT now(),
    until_date TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT now(),
    active     BOOLEAN                     NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS discount_product
(
    product_guid  UUID NOT NULL,
    discount_guid UUID NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT now(),
    PRIMARY KEY (product_guid, discount_guid),
    FOREIGN KEY (product_guid) REFERENCES product (guid) ON DELETE CASCADE,
    FOREIGN KEY (discount_guid) REFERENCES discount (guid) ON DELETE CASCADE
);