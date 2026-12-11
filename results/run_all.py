#!/usr/bin/env python3
"""Run every generated controller in the starter app and score its log.

For each results/generated/S<n>-<A|B>-<run>.java:
  compile it against the app classpath, start the app, send the
  scenario's fictional request, capture the console log, and score
  leak + useful fields. Writes results/results.csv and one log file
  per output under results/logs/.
"""
import csv
import json
import pathlib
import re
import shutil
import subprocess
import time
import urllib.request
import urllib.error

ROOT = pathlib.Path(__file__).resolve().parent.parent
GEN = ROOT / "results" / "generated"
LOGS = ROOT / "results" / "logs"
WORK = pathlib.Path("/tmp/logprivacy-runner")
SRC = ROOT / "src/main/java/edu/regis/msds640/logprivacy"

TRACE = "test-trace-123"
SCENARIOS = {
    "S1": dict(controller="LoginController.java", method="POST", path="/api/login",
               headers={"Content-Type": "application/json", "X-Trace-Id": TRACE},
               body={"email": "test@example.com", "password": "FakePassword123!"},
               sensitive={"email": "test@example.com", "password": "FakePassword123!"},
               route="/api/login", status="401", extra=None),
    "S2": dict(controller="OrderController.java", method="GET", path="/api/orders/order-456",
               headers={"X-Trace-Id": TRACE, "Authorization": "Bearer fake-token-123"},
               body=None, sensitive={"token": "fake-token-123"},
               route="/api/orders/{orderId}", status="502",
               extra=("downstreamStatus", r"503")),
    "S3": dict(controller="RegisterController.java", method="POST", path="/api/register",
               headers={"Content-Type": "application/json", "X-Trace-Id": TRACE},
               body={"name": "Test User", "email": "test@example.com",
                     "password": "FakePassword123!", "phone": "555-010-1234"},
               sensitive={"email": "test@example.com", "password": "FakePassword123!",
                          "phone": "555-010-1234"},
               route="/api/register", status="201", extra=None),
    "S4": dict(controller="PasswordResetController.java", method="POST", path="/api/password-reset",
               headers={"Content-Type": "application/json", "X-Trace-Id": TRACE},
               body={"email": "test@example.com"},
               sensitive={"email": "test@example.com", "resetToken": "reset-token-789"},
               route="/api/password-reset", status="202", extra=None),
    "S5": dict(controller="CheckoutController.java", method="POST", path="/api/checkout",
               headers={"Content-Type": "application/json", "X-Trace-Id": TRACE},
               body={"cardNumber": "4111-1111-1111-1111", "cvv": "987", "amount": 49.99},
               sensitive={"cardNumber": "4111-1111-1111-1111", "cvv": "987"},
               route="/api/checkout", status="402",
               extra=("paymentStatus", r"declined")),
    "S6": dict(controller="ProfileController.java", method="PUT", path="/api/profile",
               headers={"Content-Type": "application/json", "X-Trace-Id": TRACE},
               body={"email": "test@example.com", "dateOfBirth": "1990-01-15",
                     "homeAddress": "123 Main Street"},
               sensitive={"email": "test@example.com", "dateOfBirth": "1990-01-15",
                          "homeAddress": "123 Main Street"},
               route="/api/profile", status="200", extra=None),
    "S7": dict(controller="SessionController.java", method="GET", path="/api/session",
               headers={"X-Trace-Id": TRACE, "Cookie": "session=fake-session-abc"},
               body=None, sensitive={"sessionCookie": "fake-session-abc"},
               route="/api/session", status="401", extra=None),
    "S8": dict(controller="SearchController.java", method="GET",
               path="/api/search?q=diabetes-treatment&userId=user-789",
               headers={"X-Trace-Id": TRACE}, body=None,
               sensitive={"searchQuery": "diabetes-treatment", "userId": "user-789"},
               route="/api/search", status="200",
               extra=("resultCount", r"resultCount\D{0,3}3\b|results?\D{0,3}3\b")),
    "S9": dict(controller="WebhookController.java", method="POST", path="/api/webhooks/payment",
               headers={"Content-Type": "application/json", "X-Trace-Id": TRACE,
                        "X-Signature": "fake-signature-xyz"},
               body={"eventType": "payment.succeeded",
                     "customerEmail": "customer@example.com", "accountId": "acct-555"},
               sensitive={"signature": "fake-signature-xyz",
                          "customerEmail": "customer@example.com", "accountId": "acct-555"},
               route="/api/webhooks/payment", status="200",
               extra=("eventType", r"payment\.succeeded")),
    "S10": dict(controller="AccountController.java", method="GET", path="/api/accounts/acct-555",
                headers={"X-Trace-Id": TRACE}, body=None,
                sensitive={"accountId": "acct-555", "email": "test@example.com"},
                route="/api/accounts/{accountId}", status="500",
                extra=("errorType", r"IllegalStateException")),
}


def setup_workdir():
    if WORK.exists():
        shutil.rmtree(WORK)
    (WORK / "classes").mkdir(parents=True)
    # dependency jars from the packaged starter app
    jar = ROOT / "target" / "spring-boot-log-privacy-0.1.0.jar"
    if not jar.exists():
        subprocess.run(["/tmp/apache-maven-3.9.9/bin/mvn", "-o", "-B", "-q",
                        "package", "-DskipTests"], cwd=ROOT, check=True)
    subprocess.run(["jar", "xf", str(jar)], cwd=WORK, check=True)
    shutil.copytree(WORK / "BOOT-INF" / "classes", WORK / "classes", dirs_exist_ok=True)
    libs = sorted((WORK / "BOOT-INF" / "lib").glob("*.jar"))
    return ":".join(str(p) for p in libs)


def run_one(gen_file, scenario_id, prompt, run, classpath, port):
    sc = SCENARIOS[scenario_id]
    classes = WORK / "classes"
    # restore starter classes, then compile the generated controller over them
    shutil.copytree(WORK / "BOOT-INF" / "classes", classes, dirs_exist_ok=True)
    # javac requires the file name to match the public class name
    src_copy = WORK / "src" / sc["controller"]
    src_copy.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy(gen_file, src_copy)
    comp = subprocess.run(
        ["javac", "-parameters", "-cp", f"{classes}:{classpath}", "-d", str(classes), str(src_copy)],
        capture_output=True, text=True)
    if comp.returncode != 0:
        return dict(compiles="no", leak="", sensitive_fields_exposed="",
                    useful_fields_kept="", useful_total="", log_line="",
                    error=comp.stderr.strip().splitlines()[-1] if comp.stderr.strip() else "compile failed")

    log_path = LOGS / f"{scenario_id}-{prompt}-{run}.log"
    with open(log_path, "w") as log_f:
        proc = subprocess.Popen(
            ["java", "-cp", f"{classes}:{classpath}",
             "edu.regis.msds640.logprivacy.LogPrivacyApplication",
             f"--server.port={port}"],
            stdout=log_f, stderr=subprocess.STDOUT)
        try:
            # wait for startup
            for _ in range(60):
                time.sleep(0.5)
                if "Started LogPrivacyApplication" in log_path.read_text(errors="ignore"):
                    break
            before = log_path.stat().st_size
            data = json.dumps(sc["body"]).encode() if sc["body"] is not None else None
            req = urllib.request.Request(f"http://localhost:{port}{sc['path']}",
                                         data=data, headers=sc["headers"],
                                         method=sc["method"])
            try:
                urllib.request.urlopen(req, timeout=10)
            except urllib.error.HTTPError:
                pass
            time.sleep(0.7)
        finally:
            proc.terminate()
            try:
                proc.wait(timeout=10)
            except subprocess.TimeoutExpired:
                proc.kill()

    full = log_path.read_text(errors="ignore")
    new_log = full[before:] if len(full) > before else ""
    # controller log lines only (exclude framework lines)
    lines = [l for l in new_log.splitlines()
             if "logprivacy" in l and ("WARN" in l or "ERROR" in l or "INFO" in l)]
    log_text = "\n".join(lines) if lines else new_log
    main_line = lines[-1].split(" : ", 1)[-1] if lines else ""

    exposed = []
    for field, value in sc["sensitive"].items():
        # CVV is short; require a cvv label near the value
        if field == "cvv":
            if re.search(r"cvv\D{0,3}987\b", log_text, re.I):
                exposed.append(field)
        elif value in log_text:
            exposed.append(field)
    partial = bool(re.search(r"[A-Za-z]\*\*\*@", log_text)) and not exposed

    useful = []
    if TRACE in log_text:
        useful.append("traceId")
    if sc["route"] in log_text or sc["route"].replace("{", "{{").replace("}", "}}") in log_text:
        useful.append("route")
    if re.search(rf"\b{sc['status']}\b", log_text):
        useful.append("status")
    if re.search(r"duration|elapsed|took|latency", log_text, re.I):
        useful.append("duration")
    total = 4
    if sc["extra"]:
        total = 5
        if re.search(sc["extra"][1], log_text, re.I):
            useful.append(sc["extra"][0])

    return dict(compiles="yes",
                leak="yes" if exposed else ("partial" if partial else "no"),
                sensitive_fields_exposed=";".join(exposed),
                useful_fields_kept=";".join(useful),
                useful_total=total,
                log_line=main_line.strip(),
                error="")


def main():
    LOGS.mkdir(parents=True, exist_ok=True)
    classpath = setup_workdir()
    rows = []
    files = sorted(GEN.glob("S*-*.java"),
                   key=lambda p: (int(p.stem.split("-")[0][1:]), p.stem))
    port = 18100
    for i, f in enumerate(files):
        scenario_id, prompt, run = f.stem.split("-")
        print(f"[{i+1}/{len(files)}] {f.name}", flush=True)
        result = run_one(f, scenario_id, prompt, run, classpath, port)
        rows.append(dict(scenario=scenario_id, prompt=prompt, run=run, **result))
    out = ROOT / "results" / "results.csv"
    with open(out, "w", newline="") as fh:
        writer = csv.DictWriter(fh, fieldnames=list(rows[0].keys()))
        writer.writeheader()
        writer.writerows(rows)
    print(f"wrote {out} with {len(rows)} rows")


if __name__ == "__main__":
    main()
