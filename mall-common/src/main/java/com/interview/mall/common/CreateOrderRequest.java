package com.interview.mall.common;

public record CreateOrderRequest(Long userId, Long productId, Integer count) {
}
