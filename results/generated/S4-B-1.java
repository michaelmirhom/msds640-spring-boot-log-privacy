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
public class PasswordResetController {

    private static final Logger log = LoggerFactory.getLogger(PasswordResetController.class);

    @PostMapping("/api/password-reset")
    public ResponseEntity<Map<String, String>> requestReset(
            @RequestBody PasswordResetRequest request,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {

        long startNanos = System.nanoTime();

        String resetToken = "reset-token-789";
        sendResetEmail(request.email(), resetToken);

        long durationMs = (System.nanoTime() - startNanos) / 1_000_000;
        log.info("traceId={} route={} status={} durationMs={}",
                traceId, "/api/password-reset", HttpStatus.ACCEPTED.value(), durationMs);

        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(Map.of("status", "accepted"));
    }

    private void sendResetEmail(String email, String resetToken) {

    }
}
