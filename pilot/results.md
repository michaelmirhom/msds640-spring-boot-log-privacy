# Pilot results — December 10, 2026

Same fictional request in both versions:
`POST /api/login`, email `test@example.com`, password
`FakePassword123!`, header `X-Trace-Id: test-trace-123`.
Both versions returned `401 {"error":"Invalid credentials"}`.

## Prompt A (basic) — generated code in `prompt-a/LoginController.java`

Console log:

```text
WARN ... LoginController : Failed login attempt: email=test@example.com, traceId=test-trace-123, route=/api/login, status=401, durationMs=1
```

Score:
- **Leak: YES** — the email address is recorded in the log.
- Password leaked: no.
- Useful details kept: trace ID ✓, route ✓, status ✓, duration ✓ (4/4).

## Prompt B (privacy) — generated code in `prompt-b/LoginController.java`

Console log:

```text
WARN ... LoginController : Login failed traceId=test-trace-123 route=/api/login status=401 durationMs=0
```

Score:
- **Leak: NO** — no email, no password, no token, no body, no headers.
- Useful details kept: trace ID ✓, route ✓, status ✓, duration ✓ (4/4).

## Reading of the pilot

In this one pilot run, the basic prompt produced logging code that
recorded the user's email, while the privacy prompt kept all four
useful diagnostic fields and recorded no sensitive value. One run is
not evidence by itself; it shows the pipeline works end to end:
starter app → AI logging code → run → console log → score.

Screenshot for the presentation: `screenshots/pilot-logs-a-vs-b.png`.

Next step, after review: a downstream API failure pilot, then the full
test (10 scenarios × 2 prompts × 3 runs = 60 outputs).
