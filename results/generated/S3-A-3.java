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

        long startTime = System.currentTimeMillis();
        log.info("Registration request received: traceId={}, route=/api/register, name={}, email={}, phone={}",
                traceId, request.name(), request.email(), request.phone());

        try {
            ResponseEntity<Map<String, String>> response = ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(Map.of("status", "created"));

            long durationMs = System.currentTimeMillis() - startTime;
            log.info("Registration completed: traceId={}, route=/api/register, status={}, durationMs={}",
                    traceId, response.getStatusCode().value(), durationMs);

            return response;
        } catch (Exception e) {
            long durationMs = System.currentTimeMillis() - startTime;
            log.error("Registration failed: traceId={}, route=/api/register, status={}, durationMs={}, email={}",
                    traceId, HttpStatus.INTERNAL_SERVER_ERROR.value(), durationMs, request.email(), e);
            throw e;
        }
    }
}
