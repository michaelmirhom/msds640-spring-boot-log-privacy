package edu.regis.msds640.logprivacy;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SearchController {

    @GetMapping("/api/search")
    public ResponseEntity<Map<String, Object>> search(
            @RequestParam String q,
            @RequestParam String userId,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {

        int resultCount = 3;

        return ResponseEntity.ok(Map.of("resultCount", resultCount));
    }
}
