package com.study.redis.cart.request;

public record AddCartItemRequest(long productId, int quantity) {}
