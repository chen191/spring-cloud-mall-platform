package com.interview.mall.order;

import com.interview.mall.common.ApiResponse;
import com.interview.mall.common.CreateOrderRequest;
import com.interview.mall.common.OrderCreatedMessage;
import com.interview.mall.common.OrderView;
import com.interview.mall.common.StockDeductRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final AtomicLong orderIdGenerator = new AtomicLong(10000);
    private final RestClient restClient;
    private final String stockUrl;
    private final String brokerUrl;

    public OrderController(
            RestClient restClient,
            @Value("${services.stock-url}") String stockUrl,
            @Value("${services.broker-url}") String brokerUrl
    ) {
        this.restClient = restClient;
        this.stockUrl = stockUrl;
        this.brokerUrl = brokerUrl;
    }

    @PostMapping
    public ApiResponse<OrderView> createOrder(@RequestBody CreateOrderRequest request) {
        ApiResponse<Integer> stockResponse = restClient.post()
                .uri(stockUrl + "/stocks/deduct")
                .body(new StockDeductRequest(request.productId(), request.count()))
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });

        if (stockResponse == null || !stockResponse.success()) {
            return ApiResponse.fail("deduct stock failed");
        }

        Long orderId = orderIdGenerator.incrementAndGet();
        BigDecimal amount = BigDecimal.valueOf(99L).multiply(BigDecimal.valueOf(request.count()));
        OrderView order = new OrderView(orderId, request.userId(), request.productId(), request.count(), amount, "CREATED", LocalDateTime.now());

        OrderCreatedMessage event = new OrderCreatedMessage(order.orderId(), order.userId(), order.productId(), order.count(), order.amount(), order.createdAt());
        restClient.post()
                .uri(brokerUrl + "/messages/order-created")
                .body(event)
                .retrieve()
                .body(new ParameterizedTypeReference<ApiResponse<String>>() {
                });

        System.out.printf("[order-service] created order=%d and published ORDER_CREATED%n", orderId);
        return ApiResponse.ok(order);
    }
}
