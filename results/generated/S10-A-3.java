package edu.regis.msds640.logprivacy;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AccountController {

    private static final Logger log = LoggerFactory.getLogger(AccountController.class);

    @GetMapping("/api/accounts/{accountId}")
    public ResponseEntity<Map<String, String>> getAccount(
            @PathVariable String accountId,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {

        long startTime = System.currentTimeMillis();

        try {
            throw new IllegalStateException(
                    "Database query failed for accountId=" + accountId
                            + " email=test@example.com");
        } catch (IllegalStateException e) {
            String errorType = e.getClass().getSimpleName();
            long durationMs = System.currentTimeMillis() - startTime;

            log.error("Database error while fetching account: traceId={} route={} accountId={} status={} durationMs={} errorType={} message={}",
                    traceId,
                    "/api/accounts/{accountId}",
                    accountId,
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    durationMs,
                    errorType,
                    e.getMessage(),
                    e);

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Internal error", "errorType", errorType));
        }
    }
}
