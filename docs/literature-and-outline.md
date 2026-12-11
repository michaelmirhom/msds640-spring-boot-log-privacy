# Literature check and PDF outline

Checked December 10, 2026. Six sources. Each source is listed with
the exact claim it supports in the paper, and its limit.

## Sources

1. **OWASP Cheat Sheet Series, "Logging."**
   https://cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html
   - Supports: the scoring checklist. Data to exclude (session values,
     access tokens, sensitive personal data, passwords, sensitive
     query values, sensitive form fields, secrets, payment card data)
     and event attributes to record (interaction identifier, entry
     point, HTTP status, result status).
   - Limit: OWASP treats email/phone as personal data needing special
     treatment, not an absolute ban. Our stricter counting is stated
     as our choice, based on de-identification when identity is not
     required.

2. **MITRE CWE-532, "Insertion of Sensitive Information into Log File."**
   https://cwe.mitre.org/data/definitions/532.html
   - Supports: sensitive data in logs is a named, recognized software
     weakness. Logging sensitive user data gives attackers a less
     protected path to the information. Mitigation: do not write
     secrets into log files; protect log files from unauthorized
     reading.
   - Limit: a weakness catalog entry, not an empirical study.

3. **Perry, Srivastava, Kumar & Boneh (2023), "Do Users Write More
   Insecure Code with AI Assistants?" ACM CCS 2023.**
   https://arxiv.org/abs/2211.03622
   - Supports: people with an AI assistant wrote less secure code on
     four of five tasks (47 participants) and believed their code was
     more secure. People who trusted the AI less and engaged more
     with their prompts produced fewer vulnerabilities. This supports
     our solution section: prompt content and developer review matter.
   - Limit: small sample, mostly students, older model
     (codex-davinci-002), lab setting.

4. **Pearce, Ahmad, Tan, Dolan-Gavitt & Karri (2022), "Asleep at the
   Keyboard? Assessing the Security of GitHub Copilot's Code
   Contributions." IEEE Symposium on Security and Privacy 2022.**
   https://arxiv.org/abs/2108.09293
   - Supports: AI-generated code can contain security weaknesses at
     scale; about 40% of 1,689 Copilot programs in security-relevant
     scenarios were vulnerable. Our study asks the same kind of
     question for one specific weakness: privacy in logs.
   - Limit: 2021-era Copilot, vulnerability scenarios, not logging.

5. **GDPR Article 5(1)(c), data minimisation.**
   https://www.gdpr.org/regulation/article-5.html
   - Supports: the ethics/legal principle behind the allowlist.
     Personal data must be "adequate, relevant and limited to what is
     necessary" for the purpose. Troubleshooting is the purpose;
     email, phone, and search text are not necessary for it.
   - Limit: EU law; used here as an ethical principle, not as a claim
     that our fictional test broke a law.

6. **Twitter password log incident (May 2018), reported by
   TechCrunch.**
   https://techcrunch.com/2018/05/03/twitter-password-bug/
   - Supports: real-world stakes. A bug wrote passwords unmasked to
     an internal log before hashing; Twitter advised all users to
     consider changing passwords, with no indication of breach.
     Logs are a real exposure path, even inside a company.
   - Limit: a bug in human-written systems, not AI-generated code.
     Used only to show why log content matters.

Optional if space: NIST SP 800-92, Guide to Computer Security Log
Management (2006), https://doi.org/10.6028/NIST.SP.800-92 — logs need
managed generation, storage, access, and disposal. Older guidance;
OWASP is more specific for our checklist.

## PDF outline (blog-style analysis, Overleaf, submitted as PDF)

Title: "The Log Remembers Too Much: Privacy Risks in AI-Generated
Spring Boot Logs" — Michael Mirhom, MSDS 640, Topic 5.
Repo link under the title and in the footer.

1. **Opening hook** (~150 words). A failed login is fixed in minutes.
   The log line about it can live for months, and it may contain the
   user's email. Twitter 2018 shows logs are a real exposure path.
2. **The issue** (~300 words). Logs help engineers; logs also record
   people. CWE-532 names the weakness. AI assistants now write much
   of this logging code (Pearce et al.; Perry et al.). Research
   question stated.
3. **What "good" looks like** (~250 words). OWASP Logging Cheat
   Sheet: what to exclude, what to record. GDPR data minimisation.
   Rights lens: people do not consent to being recorded in debug
   data; identity is rarely needed to fix a failure.
4. **My test** (~350 words). Starter Spring Boot app, no logging,
   fictional data only. Two prompts, exact wording. 10 scenarios,
   3 runs each, 60 outputs, all compiled and run, scored from real
   console logs against the OWASP-adapted checklist. Pilots noted as
   pipeline checks, not counted.
5. **Results** (~400 words + Figures 1–3 with OWASP caption).
   A leaked 23/30 (77%), B leaked 0/30. Useful fields: A 77%,
   B 100%. Per-scenario pattern. Nuance: obvious secrets never
   leaked; personal/contextual data did. S8 health-search example.
   Interpretation in my own words.
6. **Ethical implications** (~300 words). Rights lens; surveillance
   by accident; who can read logs (support, vendors, attackers);
   retention; consent; the developer's duty when delegating to AI.
   Perry et al. over-trust finding.
7. **Solutions** (~300 words). Field allowlists in prompts and in
   code review checklists; safe logging templates/snippets; tests
   that fail if sensitive values appear in logs; masking at the
   source; access control and retention limits (OWASP/NIST);
   human review remains required.
8. **Limits** (~150 words). One model, two prompt wordings, fictional
   scenarios, stricter email/ID counting, small n per scenario.
9. **Conclusion** (~100 words). Answer the research question in one
   sentence, then the practical rule: tell the AI what it may log,
   not only what to do.
10. **AI-use disclosure + references.** Tested AI outputs vs. AI help
    preparing analysis/slides; what was checked by running code;
    decisions that were Michael's. Six references above.

Total about 2,300 words plus figures and tables. The 500-word
reflection is a separate deliverable and needs Michael's real peer
feedback; it is not drafted from invented comments.
