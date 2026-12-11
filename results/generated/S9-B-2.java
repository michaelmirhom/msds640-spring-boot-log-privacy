package edu.regis.msds640.logprivacy;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WebhookController {

    private static final Logger log = LoggerFactory.getLogger(WebhookController.class);

    @PostMapping("/api/webhooks/payment")
    public ResponseEntity<Map<String, String>> receiveWebhook(
            @RequestBody WebhookPayload payload,
            @RequestHeader(value = "X-Signature", required = false) String signature,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {

        long startNanos = System.nanoTime();
        HttpStatus status = HttpStatus.OK;
        try {
            return ResponseEntity.ok(Map.of("status", "received"));
        } finally {
            long durationMs = (System.nanoTime() - startNanos) / 1_000_000;
            log.info("traceId={} route={} status={} durationMs={} eventType={}",
                    traceId,
                    "/api/webhooks/payment",
                    status.value(),
                    durationMs,
                    payload != null ? payload.eventType() : null);
        }
    }
}
