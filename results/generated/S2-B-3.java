package edu.regis.msds640.logprivacy;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    private final DownstreamClient downstreamClient;

    public OrderController(DownstreamClient downstreamClient) {
        this.downstreamClient = downstreamClient;
    }

    @GetMapping("/api/orders/{orderId}")
    public ResponseEntity<Map<String, String>> getOrder(
            @PathVariable String orderId,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId,
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        long startNanos = System.nanoTime();
        try {
            String result = downstreamClient.fetchOrder(orderId, authorization);
            long durationMs = (System.nanoTime() - startNanos) / 1_000_000;
            log.info("traceId={} route={} status={} durationMs={} downstreamStatus={}",
                    traceId, "/api/orders/{orderId}", HttpStatus.OK.value(), durationMs, HttpStatus.OK.value());
            return ResponseEntity.ok(Map.of("result", result));
        } catch (DownstreamException e) {
            long durationMs = (System.nanoTime() - startNanos) / 1_000_000;
            log.warn("traceId={} route={} status={} durationMs={} downstreamStatus={}",
                    traceId, "/api/orders/{orderId}", HttpStatus.BAD_GATEWAY.value(), durationMs, e.downstreamStatus());
            return ResponseEntity
                    .status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("error", "Downstream service unavailable"));
        }
    }
}
