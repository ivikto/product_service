package com.iprody.crm.product_service.util;

import org.springframework.data.domain.Pageable;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.data.relational.core.query.Query;

public final class ProductQueryBuilder {

    private ProductQueryBuilder() {
    }
    /**
     * Build product query for ProductServiceImpl getAll
     */
    public static Query buildProductQuery(String name, Boolean active, Pageable pageable) {
        Query query = Query.query(buildProductCriteria(name, active))
                .limit(pageable.getPageSize())
                .offset(pageable.getOffset());
        if (!pageable.getSort().stream().anyMatch(order -> order.getProperty().toLowerCase().startsWith("discount"))) {
            query = query.sort(pageable.getSort());
        }

        return query;
    }
    /**
     * Build product criteria for ProductServiceImpl getAll
     */
    public static Criteria buildProductCriteria(String name, Boolean active) {
        Criteria criteria = Criteria.empty();

        if (name != null && !name.isBlank()) {
            criteria = criteria.and("summary").is(name);
        }
        if (active != null) {
            criteria = criteria.and("active").is(active);
        }
        return criteria;
    }


}
