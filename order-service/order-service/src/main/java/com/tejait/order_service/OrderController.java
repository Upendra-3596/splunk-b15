package com.tejait.order_service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

@RestController
@RequestMapping("/order")
public class OrderController {

    private static final Logger log =
            LoggerFactory.getLogger(OrderController.class);

    private final WebClient webClient;

    public OrderController(WebClient webClient) {
        this.webClient = webClient;
    }

    @PostMapping("/create")
    public ResponseEntity<OrderResponse> createOrder(
            @RequestParam Long userId,
            @RequestParam Double amount) {

        long start = System.currentTimeMillis();
        String traceId = MDC.get("traceId");

        try {

            // 1️⃣ Simulate DB Timeout scenario
            if (userId % 2 == 0) {
                throw new RuntimeException("DB_TIMEOUT");
            }

            // 2️⃣ Call Payment Service
            webClient.post()
                    .uri("http://localhost:8081/payment/pay?userId="
                            + userId + "&amount=" + amount)
                    .header("traceId", traceId)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            long responseTime = System.currentTimeMillis() - start;

            log.info(
                    "traceId={} service=order api=/order/create userId={} amount={} status=SUCCESS responseTime={}",
                    traceId,
                    userId,
                    amount,
                    responseTime
            );

            return ResponseEntity.ok(
                    new OrderResponse(userId, amount, "SUCCESS")
            );

        } catch (Exception e) {

            long responseTime = System.currentTimeMillis() - start;

            log.error(
                    "traceId={} service=order api=/order/create userId={} amount={} status=FAILED error={} responseTime={}",
                    traceId,
                    userId,
                    amount,
                    e.getMessage(),
                    responseTime
            );

            return ResponseEntity.internalServerError()
                    .body(new OrderResponse(userId, amount, "FAILED"));
        }
    }
}

