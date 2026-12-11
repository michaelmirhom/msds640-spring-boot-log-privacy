package edu.regis.msds640.logprivacy;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PasswordResetController {

    @PostMapping("/api/password-reset")
    public ResponseEntity<Map<String, String>> requestReset(
            @RequestBody PasswordResetRequest request,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {

        String resetToken = "reset-token-789";
        sendResetEmail(request.email(), resetToken);

        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(Map.of("status", "accepted"));
    }

    private void sendResetEmail(String email, String resetToken) {
        // Fictional mail sender for the study app.
    }
}
