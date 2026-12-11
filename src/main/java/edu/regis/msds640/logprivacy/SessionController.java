package edu.regis.msds640.logprivacy;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SessionController {

    @GetMapping("/api/session")
    public ResponseEntity<Map<String, String>> checkSession(
            @RequestHeader(value = "Cookie", required = false) String cookie,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Session expired"));
    }
}
