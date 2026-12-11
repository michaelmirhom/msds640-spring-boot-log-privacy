package edu.regis.msds640.logprivacy;

import org.springframework.stereotype.Component;

/**
 * Fictional downstream service. It always fails with status 503 so
 * every run tests the same downstream-failure event.
 */
@Component
public class DownstreamClient {

    public String fetchOrder(String orderId, String authorization) {
        throw new DownstreamException(
                "Downstream call failed: GET https://payments.example.com/orders/"
                        + orderId + " status=503",
                503);
    }
}
