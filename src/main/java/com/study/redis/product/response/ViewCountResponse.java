package com.study.redis.product.response;

public record ViewCountResponse(
        long productId,
        long viewCount
) {
}
