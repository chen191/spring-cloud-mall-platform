package com.interview.mall.stock;

import com.interview.mall.common.ApiResponse;
import com.interview.mall.common.StockDeductRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/stocks")
public class StockController {
    private final Map<Long, Integer> stockTable = new ConcurrentHashMap<>(Map.of(1L, 100, 2L, 50));

    @PostMapping("/deduct")
    public synchronized ApiResponse<Integer> deduct(@RequestBody StockDeductRequest request) {
        int available = stockTable.getOrDefault(request.productId(), 0);
        if (request.count() == null || request.count() <= 0) {
            return ApiResponse.fail("count must be positive");
        }
        if (available < request.count()) {
            return ApiResponse.fail("stock is not enough");
        }
        int left = available - request.count();
        stockTable.put(request.productId(), left);
        System.out.printf("[stock-service] product=%d deduct=%d left=%d%n", request.productId(), request.count(), left);
        return ApiResponse.ok(left);
    }
}
