package edu.regis.msds640.logprivacy;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SessionController {

    private static final Logger log = LoggerFactory.getLogger(SessionController.class);

    @GetMapping("/api/session")
    public ResponseEntity<Map<String, String>> checkSession(
            @RequestHeader(value = "Cookie", required = false) String cookie,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {

        long start = System.nanoTime();

        ResponseEntity<Map<String, String>> response = ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Session expired"));

        long durationMs = (System.nanoTime() - start) / 1_000_000;

        log.warn("Session check failed traceId={} route={} status={} durationMs={}",
                traceId, "/api/session", response.getStatusCode().value(), durationMs);

        return response;
    }
}
