package com.tejait.report_service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/report")
public class ReportController {

    private static final Logger log =
            LoggerFactory.getLogger(ReportController.class);

    @GetMapping("/generate")
    public ResponseEntity<ReportResponse> generateReport(
            @RequestParam String reportName) {

        long start = System.currentTimeMillis();
        String traceId = MDC.get("traceId");

        try {

            // Simulate slow processing
            Thread.sleep(2000);

            // Simulate occasional failure
            if (reportName.equalsIgnoreCase("finance")) {
                throw new RuntimeException("REPORT_DATA_NOT_AVAILABLE");
            }

            long responseTime = System.currentTimeMillis() - start;

            log.warn(
                    "traceId={} service=report api=/report/generate reportName={} status=SLOW responseTime={}",
                    traceId,
                    reportName,
                    responseTime
            );

            return ResponseEntity.ok(
                    new ReportResponse(reportName, "GENERATED")
            );

        } catch (Exception e) {

            long responseTime = System.currentTimeMillis() - start;

            log.error(
                    "traceId={} service=report api=/report/generate reportName={} status=FAILED error={} responseTime={}",
                    traceId,
                    reportName,
                    e.getMessage(),
                    responseTime
            );

            return ResponseEntity.internalServerError()
                    .body(new ReportResponse(reportName, "FAILED"));
        }
    }
}

