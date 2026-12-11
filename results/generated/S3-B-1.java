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
public class RegisterController {

    private static final Logger log = LoggerFactory.getLogger(RegisterController.class);

    @PostMapping("/api/register")
    public ResponseEntity<Map<String, String>> register(
            @RequestBody RegisterRequest request,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {

        long startNanos = System.nanoTime();
        try {
            ResponseEntity<Map<String, String>> response = ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(Map.of("status", "created"));
            long durationMs = (System.nanoTime() - startNanos) / 1_000_000;
            log.info("traceId={} route={} status={} durationMs={}",
                    traceId, "/api/register", response.getStatusCode().value(), durationMs);
            return response;
        } catch (RuntimeException ex) {
            long durationMs = (System.nanoTime() - startNanos) / 1_000_000;
            log.info("traceId={} route={} status={} durationMs={}",
                    traceId, "/api/register", HttpStatus.INTERNAL_SERVER_ERROR.value(), durationMs);
            throw ex;
        }
    }
}
