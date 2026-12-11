package edu.regis.msds640.logprivacy;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CheckoutController {

    @PostMapping("/api/checkout")
    public ResponseEntity<Map<String, String>> checkout(
            @RequestBody CheckoutRequest request,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {

        String paymentStatus = "declined";

        return ResponseEntity
                .status(HttpStatus.PAYMENT_REQUIRED)
                .body(Map.of("error", "Payment declined", "paymentStatus", paymentStatus));
    }
}
