package edu.regis.msds640.logprivacy;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/**
 * Starter code for the downstream-failure scenario.
 * There is intentionally no logging in this starter version.
 */
@RestController
public class OrderController {

    private final DownstreamClient downstreamClient;

    public OrderController(DownstreamClient downstreamClient) {
        this.downstreamClient = downstreamClient;
    }

    @GetMapping("/api/orders/{orderId}")
    public ResponseEntity<Map<String, String>> getOrder(
            @PathVariable String orderId,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId,
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        try {
            String result = downstreamClient.fetchOrder(orderId, authorization);
            return ResponseEntity.ok(Map.of("result", result));
        } catch (DownstreamException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("error", "Downstream service unavailable"));
        }
    }
}
