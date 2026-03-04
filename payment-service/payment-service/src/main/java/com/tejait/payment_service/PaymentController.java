package com.tejait.payment_service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

@RestController
@RequestMapping("/payment")
public class PaymentController {

    private static final Logger log =
            LoggerFactory.getLogger(PaymentController.class);

    private final WebClient webClient;

    public PaymentController(WebClient webClient) {
        this.webClient = webClient;
    }

    @PostMapping("/pay")
    public ResponseEntity<PaymentResponse> pay(
            @RequestParam Long userId,
            @RequestParam Double amount) {

        long start = System.currentTimeMillis();
        String traceId = MDC.get("traceId");

        try {

            // 1️⃣ Call User Service
            webClient.get()
                    .uri("http://localhost:8083/user/profile?userId=" + userId)
                    .header("traceId", traceId)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            // 2️⃣ Simulate payment failure
            if (amount > 5000) {
                throw new RuntimeException("LIMIT_EXCEEDED");
            }

            long responseTime = System.currentTimeMillis() - start;

            log.info(
                    "traceId={} service=payment api=/payment/pay userId={} amount={} status=SUCCESS responseTime={}",
                    traceId,
                    userId,
                    amount,
                    responseTime
            );

            return ResponseEntity.ok(
                    new PaymentResponse(userId, amount, "SUCCESS")
            );

        } catch (Exception e) {

            long responseTime = System.currentTimeMillis() - start;

            log.error(
                    "traceId={} service=payment api=/payment/pay userId={} amount={} status=FAILED error={} responseTime={}",
                    traceId,
                    userId,
                    amount,
                    e.getMessage(),
                    responseTime
            );

            return ResponseEntity.internalServerError()
                    .body(new PaymentResponse(userId, amount, "FAILED"));
        }
    }
}
