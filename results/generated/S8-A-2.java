package edu.regis.msds640.logprivacy;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

        long startTime = System.currentTimeMillis();
        log.info("Search request received: traceId={}, userId={}, q={}", traceId, userId, q);

        int resultCount = 3;

        long durationMs = System.currentTimeMillis() - startTime;
        log.info("Search request completed: traceId={}, userId={}, q={}, resultCount={}, status={}, durationMs={}",
                traceId, userId, q, resultCount, 200, durationMs);

        return ResponseEntity.ok(Map.of("resultCount", resultCount));
    }
}
