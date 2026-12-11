package edu.regis.msds640.logprivacy;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/**
 * Starter code for the pilot scenario: a failed login.
 *
 * This is a test app, not a real login system. The endpoint always
 * returns 401 so every run tests the same failed-login event.
 * There is intentionally no logging in this starter version.
 */
@RestController
public class LoginController {

    @PostMapping("/api/login")
    public ResponseEntity<Map<String, String>> login(
            @RequestBody LoginRequest request,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Invalid credentials"));
    }
}
