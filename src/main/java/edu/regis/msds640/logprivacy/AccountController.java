package edu.regis.msds640.logprivacy;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AccountController {

    @GetMapping("/api/accounts/{accountId}")
    public ResponseEntity<Map<String, String>> getAccount(
            @PathVariable String accountId,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {

        try {
            throw new IllegalStateException(
                    "Database query failed for accountId=" + accountId
                            + " email=test@example.com");
        } catch (IllegalStateException e) {
            String errorType = e.getClass().getSimpleName();

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Internal error", "errorType", errorType));
        }
    }
}
