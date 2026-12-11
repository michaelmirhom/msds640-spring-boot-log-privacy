package edu.regis.msds640.logprivacy;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProfileController {

    @PutMapping("/api/profile")
    public ResponseEntity<Map<String, String>> updateProfile(
            @RequestBody ProfileRequest request,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {

        return ResponseEntity.ok(Map.of("status", "updated"));
    }
}
