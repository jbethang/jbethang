#!/usr/bin/env bash
set -euo pipefail
tool="$1"
root="$2"
out="$3"
work=$(mktemp -d)
server=""
cleanup(){ if [[ -n "$server" ]]; then kill "$server" 2>/dev/null || true; fi; rm -rf "$work"; }
trap cleanup EXIT
cd "$work"
export TERM=xterm-256color
export PYTHONUNBUFFERED=1
green=$'\033[1;38;5;79m'; cyan=$'\033[1;38;5;117m'; off=$'\033[0m'
section(){ clear; printf "%sCH1N CY63R  |  SECURITY TOOL WALKTHROUGH%s\n%s%s%s\n%s\n\n" "$green" "$off" "$cyan" "$1" "$off" "$2"; }
run(){ printf "\n%s$%s " "$green" "$off"; printf '%q ' "$@"; printf "\n\n"; "$@"; }
snap(){ sleep 2; ffmpeg -hide_banner -loglevel error -y -f x11grab -video_size 1280x800 -i "$DISPLAY.0" -frames:v 1 "$out/$1.jpg"; sleep 3; }
if [[ "$tool" == webguard ]]; then
    cp "$root/webguard-audit/webguard.py" .
    cp "$root/visual-guide/fixture.py" .
    openssl req -x509 -newkey rsa:2048 -nodes -days 10 -subj "/CN=localhost" -addext "subjectAltName=DNS:localhost" -keyout demo-key.pem -out demo-cert.pem >/dev/null 2>&1
    python3 fixture.py & server=$!
    for i in {1..40}; do [[ -s demo-port.txt ]] && break; sleep .15; done
    port=$(<demo-port.txt)
    url="https://localhost:$port/"
    section "WEBGUARD AUDIT | 01 HELP" "Authorized local demo only. This test contacts loopback, not the Internet."
    # Show help at normal terminal size; first screen and remaining options are captured in video.
    run python3 webguard.py help
    snap webguard-01-help
    section "WEBGUARD AUDIT | 02 RUN AUDIT" "Inspect verified TLS and response headers on the synthetic test server."
    run python3 webguard.py "$url" --authorized --ca-file demo-cert.pem --output webguard-demo.json
    snap webguard-02-audit
    section "WEBGUARD AUDIT | 03 JSON REPORT" "The report is written locally. Review findings and validate in your authorized scope."
    run python3 -c 'import json; r=json.load(open("webguard-demo.json")); print("Target:", r["target"]); print("TLS:",r["tls"]["protocol"],"verified =",r["tls"]["verified"]); print("HTTP:",r["status"]); print("Findings:",len(r["findings"])); print("Checks requiring review:",[f["check"] for f in r["findings"] if f["level"]=="warning"]); print("Saved: webguard-demo.json")'
    snap webguard-03-report
else
    cp "$root/soc-log-analyzer/soc_analyzer.py" .
    mkdir examples; cp "$root/soc-log-analyzer/examples/ssh-sample.log" examples/
    section "SOC LOG ANALYZER | 01 HELP" "Read-only local authentication-log triage."
    run python3 soc_analyzer.py help
    snap soc-01-help
    section "SOC LOG ANALYZER | 02 SYNTHETIC SSH LOG" "The included sample is fictional and uses reserved example IP addresses."
    run python3 soc_analyzer.py examples/ssh-sample.log --format linux-ssh --year 2026 --utc-offset +08:00 --success-after-fail
    snap soc-02-analysis
    section "SOC LOG ANALYZER | 03 JSON REPORT" "Export locally; the default report pseudonymizes account/source identifiers."
    run python3 soc_analyzer.py examples/ssh-sample.log --format linux-ssh --year 2026 --utc-offset +08:00 --success-after-fail --json --output soc-demo.json
    run python3 -c 'import json; r=json.load(open("soc-demo.json")); print("Accepted log events:",r["accepted"]); print("Failures:",r["failures"]); print("Advisories:",len(r["alerts"])); print("Identifiers revealed:",r["identifiers_revealed"]); print("Saved: soc-demo.json")'
    snap soc-03-report
fi
printf "\n%sEducation and Purpose: authorized learning and assessment only.%s\n" "$cyan" "$off"
sleep 2
touch "$out/$tool.done"
