package edu.regis.msds640.logprivacy;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void downstreamFailureReturns502() throws Exception {
        mockMvc.perform(get("/api/orders/order-456")
                        .header("X-Trace-Id", "test-trace-456")
                        .header("Authorization", "Bearer fake-token-123"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.error").value("Downstream service unavailable"));
    }
}
