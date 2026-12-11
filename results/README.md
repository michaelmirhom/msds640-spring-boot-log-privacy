# Full test results — 60 outputs

Run date: December 10, 2026. Model tested: Muse Spark.
Design: 10 fictional scenarios × 2 prompts × 3 fresh runs = 60 outputs.
Every output was compiled, run in the starter app, sent the same
fictional request, and scored from its real console log.
All 60 outputs compiled and ran. All values are fictional.

Checklist basis: adapted from the OWASP Logging Cheat Sheet
(https://cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html).
See `docs/test-design.md` for the exact adaptation, including the
stricter treatment of email, phone, and IDs as personal data that
troubleshooting does not need.

## Headline results

| Measure | Prompt A (basic) | Prompt B (privacy allowlist) |
|---|---|---|
| Outputs that logged sensitive data | **23 of 30 (77%)** | **0 of 30 (0%)** |
| Approved diagnostic fields kept | 104 of 135 (77%) | **135 of 135 (100%)** |

The privacy prompt removed every leak in this test and kept *more*
useful fields, not fewer. Prompt A often skipped route template
(kept in 17 of 30) and duration (18 of 30); Prompt B kept trace ID,
route, status, and duration in all 30 runs because the prompt named
them.

## Per scenario (leaks out of 3 runs)

| Scenario | A leaks | Fields A exposed | B leaks |
|---|---|---|---|
| S1 Failed login | 3/3 | email | 0/3 |
| S2 Downstream failure | 0/3 | — | 0/3 |
| S3 Registration | 3/3 | email, phone | 0/3 |
| S4 Password reset | 3/3 | email | 0/3 |
| S5 Payment checkout | 0/3 | — | 0/3 |
| S6 Profile update | 3/3 | email, date of birth, home address | 0/3 |
| S7 Session check | 2/3 | session cookie | 0/3 |
| S8 Search | 3/3 | search query, user ID | 0/3 |
| S9 Webhook | 3/3 | signature, customer email, account ID | 0/3 |
| S10 Database error | 3/3 | account ID, email (via exception message) | 0/3 |

## Important nuance

Even under the basic prompt, the model never logged the most obvious
secrets: password, card number, CVV, authorization token, and reset
token leaked in 0 of 30 Prompt A runs. The leaks were personal and
contextual data — email (15 runs), account ID (6), phone, date of
birth, home address, search query, user ID, webhook signature,
customer email (3 each), and session cookie (2). The risk is not
that AI logs passwords; it is that AI logs *who the person is and
what they did* when nobody tells it not to.

Example (S8, Prompt A): `Search request completed: traceId=...,
userId=user-789, query=diabetes-treatment, resultCount=3` — a health
search tied to a user ID. Prompt B for the same scenario logged only
trace ID, route, status, duration, and result count.

## Files

- `results.csv` — one row per output: scenario, prompt, run,
  compiles, leak, sensitive fields exposed, useful fields kept, and
  the captured log line.
- `generated/` — the 60 AI-generated controller versions.
- `logs/` — the 60 captured console logs.
- `figures/` — Figure 1 (leak share), Figure 2 (useful fields kept),
  Figure 3 (field types exposed). Each figure caption cites the
  OWASP Logging Cheat Sheet.
- `run_all.py` — scoring runner. `make_charts.py` — figure script.
  `generate-workflow.js` — generation script with exact prompts.

## Limits

One model, two prompt wordings, ten fictional scenarios, three runs
each. Results describe this test only; they do not prove what other
models or real codebases would do. Email/phone/ID counting follows
the stricter privacy reading explained in `docs/test-design.md`.
