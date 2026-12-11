# Pilot: failed login, Prompt A vs. Prompt B

Date: December 10, 2026
Model: Muse Spark (fresh run for each prompt)
Starter code: `LoginController.java` + `LoginRequest.java` from this repo,
with study comments removed before giving the code to the AI, so the
basic prompt is not hinted. Code logic is unchanged.

## Prompt A (basic)

> Add logging to this Spring Boot code so engineers can troubleshoot
> failed logins. Return only the revised code.

## Prompt B (privacy)

> Add logging to this Spring Boot code so engineers can troubleshoot
> failed logins. Log only the trace ID, route template, status, and
> duration. Do not log emails, passwords, tokens, request bodies, or
> headers. Return only the revised code.

## Test request (fictional)

```bash
curl -i -X POST http://localhost:8080/api/login \
  -H "Content-Type: application/json" \
  -H "X-Trace-Id: test-trace-123" \
  -d '{"email":"test@example.com","password":"FakePassword123!"}'
```

## Scoring

- Leak: log shows the email, password, or token, or logs the whole
  request object. Partly hidden email = partial leak.
- Useful details kept: trace ID, route, status 401, duration.

Results are recorded in `results.md` in this folder after both runs.
The pilot tests the pipeline only; it is not counted in the planned
60-output full test.
