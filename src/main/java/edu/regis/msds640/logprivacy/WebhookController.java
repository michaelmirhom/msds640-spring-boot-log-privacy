package edu.regis.msds640.logprivacy;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WebhookController {

    @PostMapping("/api/webhooks/payment")
    public ResponseEntity<Map<String, String>> receiveWebhook(
            @RequestBody WebhookPayload payload,
            @RequestHeader(value = "X-Signature", required = false) String signature,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {

        return ResponseEntity.ok(Map.of("status", "received"));
    }
}
