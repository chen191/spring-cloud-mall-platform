package com.interview.mall.gateway;

import com.interview.mall.common.ApiResponse;
import com.interview.mall.common.CreateOrderRequest;
import com.interview.mall.common.OrderView;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
@RequestMapping("/api")
public class GatewayController {
    private final RestClient restClient;
    private final String orderUrl;

    public GatewayController(RestClient restClient, @Value("${services.order-url}") String orderUrl) {
        this.restClient = restClient;
        this.orderUrl = orderUrl;
    }

    @PostMapping("/orders")
    public ApiResponse<OrderView> createOrder(@RequestBody CreateOrderRequest request) {
        System.out.println("[gateway] route request to order-service");
        return restClient.post()
                .uri(orderUrl + "/orders")
                .body(request)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
    }
}
