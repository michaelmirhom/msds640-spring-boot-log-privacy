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

        long startTime = System.currentTimeMillis();
        log.info("Password reset requested: traceId={}, route=/api/password-reset, email={}",
                traceId, request.email());

        String resetToken = "reset-token-789";
        sendResetEmail(request.email(), resetToken);

        long durationMs = System.currentTimeMillis() - startTime;
        log.info("Password reset accepted: traceId={}, route=/api/password-reset, email={}, status={}, durationMs={}",
                traceId, request.email(), HttpStatus.ACCEPTED.value(), durationMs);

        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(Map.of("status", "accepted"));
    }

    private void sendResetEmail(String email, String resetToken) {

    }
}
