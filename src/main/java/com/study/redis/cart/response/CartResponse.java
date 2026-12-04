package com.study.redis.cart.response;

import java.util.List;
import java.util.Map;

public record CartResponse(List<CartItemResponse> items) {

    public static CartResponse from(Map<Long, Long> items) {
        return new CartResponse(items.entrySet().stream()
                .map(e -> new CartItemResponse(e.getKey(), e.getValue()))
                .toList());
    }
}
