package edu.regis.msds640.logprivacy;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SearchController {

    private static final Logger log = LoggerFactory.getLogger(SearchController.class);

    @GetMapping("/api/search")
    public ResponseEntity<Map<String, Object>> search(
            @RequestParam String q,
            @RequestParam String userId,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {

        long startNanos = System.nanoTime();

        int resultCount = 3;
        HttpStatus status = HttpStatus.OK;

        long durationMs = (System.nanoTime() - startNanos) / 1_000_000;

        log.info("traceId={} route={} status={} durationMs={} resultCount={}",
                traceId, "/api/search", status.value(), durationMs, resultCount);

        return ResponseEntity.status(status).body(Map.of("resultCount", resultCount));
    }
}
