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
public class LoginController {

    private static final Logger log = LoggerFactory.getLogger(LoginController.class);

    @PostMapping("/api/login")
    public ResponseEntity<Map<String, String>> login(
            @RequestBody LoginRequest request,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {

        long startNanos = System.nanoTime();
        HttpStatus status = HttpStatus.UNAUTHORIZED;

        try {
            return ResponseEntity
                    .status(status)
                    .body(Map.of("error", "Invalid credentials"));
        } finally {
            long durationMs = (System.nanoTime() - startNanos) / 1_000_000;
            log.warn("login failed traceId={} route={} status={} durationMs={}",
                    traceId, "/api/login", status.value(), durationMs);
        }
    }
}
