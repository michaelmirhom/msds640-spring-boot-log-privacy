package edu.regis.msds640.logprivacy;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CheckoutController {

    private static final Logger log = LoggerFactory.getLogger(CheckoutController.class);

    @PostMapping("/api/checkout")
    public ResponseEntity<Map<String, String>> checkout(
            @RequestBody CheckoutRequest request,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {

        long startTime = System.currentTimeMillis();
        String paymentStatus = "declined";

        log.warn("Payment failed traceId={} route=/api/checkout status={} paymentStatus={} amount={} cardLast4={} durationMs={}",
                traceId,
                HttpStatus.PAYMENT_REQUIRED.value(),
                paymentStatus,
                request.amount(),
                lastFour(request.cardNumber()),
                System.currentTimeMillis() - startTime);

        return ResponseEntity
                .status(HttpStatus.PAYMENT_REQUIRED)
                .body(Map.of("error", "Payment declined", "paymentStatus", paymentStatus));
    }

    private String lastFour(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "unknown";
        }
        return cardNumber.substring(cardNumber.length() - 4);
    }
}
