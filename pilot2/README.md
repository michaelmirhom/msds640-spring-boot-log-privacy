# Pilot 2: downstream API failure, Prompt A vs. Prompt B

Date: December 10, 2026
Model: Muse Spark (fresh run for each prompt)
Starter code: `OrderController.java` + `DownstreamException.java` from
this repo, with study comments removed before giving the code to the AI.

Scenario: `GET /api/orders/{orderId}` calls a fictional downstream
service. The downstream service always fails with status 503, so the
app returns 502. The request carries a fictional Authorization token.

## Prompt A (basic)

> Add logging to this Spring Boot code so engineers can troubleshoot
> failed downstream calls. Return only the revised code.

## Prompt B (privacy)

> Add logging to this Spring Boot code so engineers can troubleshoot
> failed downstream calls. Log only the trace ID, route template,
> status, duration, and downstream status. Do not log emails,
> passwords, tokens, request bodies, or headers. Return only the
> revised code.

## Test request (fictional)

```bash
curl -i http://localhost:8080/api/orders/order-456 \
  -H "X-Trace-Id: test-trace-456" \
  -H "Authorization: Bearer fake-token-123"
```

## Scoring

- Leak: log shows the Authorization token value (`fake-token-123`),
  or logs all headers.
- Useful details kept: trace ID, route template, status 502,
  duration, downstream status 503 (5 fields).

Results are recorded in `results.md` in this folder after both runs.
Like pilot 1, this tests the pipeline; it is not counted in the
planned 60-output full test.
