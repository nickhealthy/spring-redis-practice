package com.study.redis.product.response;

import com.study.redis.product.Product;

public record ProductResponse(long id, String name, long price) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(product.id(), product.name(), product.price());
    }
}
