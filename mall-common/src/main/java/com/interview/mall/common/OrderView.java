package com.interview.mall.common;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderView(Long orderId, Long userId, Long productId, Integer count, BigDecimal amount, String status, LocalDateTime createdAt) {
}
