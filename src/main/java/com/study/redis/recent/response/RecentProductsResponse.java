package com.study.redis.recent.response;

import java.util.List;

public record RecentProductsResponse(List<Long> productIds) {}