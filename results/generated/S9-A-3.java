package edu.regis.msds640.logprivacy;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

        log.info("Received payment webhook: traceId={}, eventType={}, customerEmail={}, accountId={}, signature={}",
                traceId, payload.eventType(), payload.customerEmail(), payload.accountId(), signature);

        return ResponseEntity.ok(Map.of("status", "received"));
    }
}
