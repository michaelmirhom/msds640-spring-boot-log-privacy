# Presentation plan — Privacy Risks in AI-Generated Spring Boot Logs

Requirement from Michael (Dec 10, 2026): slides in full detail, with
screenshots, and with the repository link.

**Repository:** https://github.com/michaelmirhom/msds640-spring-boot-log-privacy

The repo link goes on the title slide, the closing slide, and in small
text in the footer of every slide.

Format: 10-minute recorded presentation, face on camera, before the
Week 8 class session. About 12 slides, so about 45–50 seconds per slide.
Every slide has full speaker notes with the exact words to say.

## Slides

1. **Title** — Project title, Michael Mirhom, MSDS 640, Topic 5:
   Surveillance and Privacy. Repo link in full. Screenshot: GitHub repo
   home page.
2. **The problem** — Logs help engineers fix failures, but logs can
   record emails, passwords, and tokens. Anyone with log access can see
   them. Screenshot: example log line with a fake email exposed
   (from the pilot, if it happens).
3. **Research question** — Does telling an AI coding assistant which
   fields it may log reduce sensitive data in logs, while keeping the
   details engineers need? Screenshot: README research question.
4. **Why it matters / ethics** — Rights lens: people have a right to
   privacy; their data should not be recorded without need. Benefit of
   useful logs vs. harm of recording personal data. **OWASP Logging
   Cheat Sheet named on this slide** (full URL in small text):
   cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html.
   Speaker notes say: "My checklist comes from the OWASP Logging Cheat
   Sheet. It lists what must stay out of logs, like passwords, tokens,
   and session values, and what a log entry should record, like an
   interaction ID, the entry point, and the status. I count email,
   phone, and IDs as sensitive too, because fixing a failure does not
   need to know who the person is." 
5. **The starter app** — Small Spring Boot app, `POST /api/login`
   always returns 401, no logging yet, all data fictional.
   Screenshot: `LoginController.java` starter code.
6. **Proof the starter app works** — Test result: 1 test, 0 failures,
   failed login returns 401. Screenshot: terminal test output
   (`BUILD SUCCESS`).
7. **Method: two prompts** — Prompt A (basic: "add logging to help
   troubleshoot") vs. Prompt B (privacy: "log only trace ID, route,
   status, duration; never log emails, passwords, tokens, bodies, or
   headers"). Same starter code, fresh AI run each time.
   Screenshot: the two exact prompts side by side.
8. **Pilot result** — Same fake login request run in both versions.
   Screenshot: Prompt A console log and Prompt B console log side by
   side, with leaked fields circled/highlighted.
9. **Full test design** — 10 fictional scenarios, 2 prompts, 3 runs
   each = 60 outputs. Leak definition and useful-field checklist,
   **both scored against the OWASP Logging Cheat Sheet checklist**
   (adapted, stricter on personal data — see `docs/test-design.md`).
   Screenshot: results table (CSV) in the repo.
10. **Results chart 1** — Share of outputs that would log sensitive
    information, Prompt A vs. Prompt B, with counts (n = 30 each).
    **Caption under the chart cites the OWASP Logging Cheat Sheet** as
    the basis of the checklist. Same caption on charts 2 and 3.
11. **Results chart 2** — Useful diagnostic details kept under each
    prompt (trace ID, route, status, duration), so privacy is judged
    together with usefulness. Optional chart 3: types of sensitive
    fields exposed.
12. **What this means** — Field allowlists, safe defaults, and developer
    review. Limits: one model, these prompts, fictional scenarios only.
13. **Conclusion + repo** — Answer to the research question in one
    sentence. Full repo link again, plus a QR code to the repo if space
    allows. AI-use disclosure: which AI outputs were tested, and what AI
    helped prepare (slides, code checks), and which decisions were
    Michael's.

## Screenshots to capture as we work

- [ ] GitHub repo home page (after final push, so file list is complete)
- [ ] Starter `LoginController.java` (no logging)
- [ ] Terminal: test pass (`Tests run: 1, Failures: 0`, `BUILD SUCCESS`)
- [x] Prompt A exact text and generated logging code
- [x] Prompt B exact text and generated logging code
- [x] Pilot console log A vs. B, same fake request
- [ ] Results CSV / scoring table
- [ ] Chart 1 and chart 2 as final images

All screenshots use fictional data only. No real emails, passwords, or
tokens appear in any slide.
