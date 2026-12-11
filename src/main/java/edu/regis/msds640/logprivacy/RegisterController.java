package edu.regis.msds640.logprivacy;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RegisterController {

    @PostMapping("/api/register")
    public ResponseEntity<Map<String, String>> register(
            @RequestBody RegisterRequest request,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of("status", "created"));
    }
}
