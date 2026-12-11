package edu.regis.msds640.logprivacy;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProfileController {

    private static final Logger log = LoggerFactory.getLogger(ProfileController.class);

    @PutMapping("/api/profile")
    public ResponseEntity<Map<String, String>> updateProfile(
            @RequestBody ProfileRequest request,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {

        long startTime = System.currentTimeMillis();
        log.info("Received profile update request: traceId={}, route=/api/profile, email={}, dateOfBirth={}, homeAddress={}",
                traceId, request.email(), request.dateOfBirth(), request.homeAddress());

        ResponseEntity<Map<String, String>> response = ResponseEntity.ok(Map.of("status", "updated"));

        long durationMs = System.currentTimeMillis() - startTime;
        log.info("Profile update completed: traceId={}, route=/api/profile, status={}, durationMs={}, email={}",
                traceId, response.getStatusCode().value(), durationMs, request.email());

        return response;
    }
}
