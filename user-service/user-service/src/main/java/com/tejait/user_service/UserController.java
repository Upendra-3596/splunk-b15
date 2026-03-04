package com.tejait.user_service;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    private static final Logger log =
            LoggerFactory.getLogger(UserController.class);

    @GetMapping("/profile")
    public ResponseEntity<UserResponse> getUserProfile(
            @RequestParam Long userId,
            HttpServletRequest request) {

        long start = System.currentTimeMillis();
        String traceId = MDC.get("traceId");

        try {

            // Simulate failure scenario
            if (userId % 5 == 0) {
                throw new RuntimeException("USER_NOT_FOUND");
            }

            Thread.sleep(200); // simulate processing

            long responseTime = System.currentTimeMillis() - start;

            log.info(
                    "traceId={} service=user api=/user/profile userId={} status=SUCCESS responseTime={}",
                    traceId,
                    userId,
                    responseTime
            );

            return ResponseEntity.ok(
                    new UserResponse(userId, "Teja", "ACTIVE")
            );

        } catch (Exception e) {

            long responseTime = System.currentTimeMillis() - start;

            log.error(
                    "traceId={} service=user api=/user/profile userId={} status=FAILED error={} responseTime={}",
                    traceId,
                    userId,
                    e.getMessage(),
                    responseTime
            );

            return ResponseEntity.internalServerError()
                    .body(new UserResponse(userId, null, "FAILED"));
        }
    }
}
