#!/usr/bin/env python3
"""WebGuard Audit — read-only HTTPS configuration checks."""
from __future__ import annotations
import argparse
from dataclasses import asdict, dataclass
from datetime import datetime, timezone
import http.client
import json
import math
import re
import ssl
import sys
from pathlib import Path
from urllib.parse import quote, urlsplit, urljoin

SCHEMA = 1
LEVELS = {"pass": 0, "info": 1, "warning": 2, "fail": 3}
@dataclass(frozen=True)
class Finding:
    check: str
    level: str
    message: str
    guidance: str = ""

def parse_target(url: str, allow_http: bool = False):
    """Accept one explicit HTTP(S) URL; exclude userinfo and query/fragment tokens."""
    if not url or any(ord(c) <= 32 or ord(c) == 127 for c in url):
        raise ValueError("Use a valid URL without spaces or control characters.")
    p = urlsplit(url)
    if p.scheme not in ("https", "http") or not p.hostname:
        raise ValueError("Supply a full https:// URL.")
    if p.scheme == "http" and not allow_http:
        raise ValueError("Plain HTTP requires --allow-http; it is not encrypted.")
    if p.username is not None or p.password is not None or p.query or p.fragment:
        raise ValueError("Credentials, query strings, and URL fragments are not accepted.")
    port = p.port if p.port is not None else (443 if p.scheme == "https" else 80)
    if not 1 <= port <= 65535:
        raise ValueError("Invalid port.")
    return p, port

def header_map(pairs):
    result = {}
    for name, value in pairs:
        result.setdefault(name.lower(), []).append(value.strip())
    return result

def directives(value):
    result = {}
    for part in value.split(";"):
        words = part.strip().split()
        if words:
            result[words[0].lower()] = [w.lower() for w in words[1:]]
    return result

def check_headers(headers, https, status, target):
    f = []
    def add(key, level, msg, guide=""):
        f.append(Finding(key, level, msg, guide))
    def first(name):
        return headers.get(name, [""])[0]
    if https:
        hsts = headers.get("strict-transport-security", [])
        maxage = re.search(r"(?:^|;)\s*max-age\s*=\s*(\d+)\s*(?:;|$)", first("strict-transport-security"), re.I)
        if len(hsts) > 1:
            add("hsts","warning","Multiple HSTS headers; check conflicting values.","Send one consistent policy.")
        elif maxage and int(maxage.group(1)) >= 15552000:
            add("hsts","pass","HSTS max-age is at least 180 days.")
        else:
            add("hsts","warning","HSTS absent, disabled, malformed, or shorter than 180 days.","When HTTPS is ready, choose an appropriate HSTS duration; stage includeSubDomains/preload carefully.")
    else:
        add("hsts","info","HSTS is only effective over HTTPS.")
    csp_all = headers.get("content-security-policy", [])
    csp = [directives(x) for x in csp_all if x.strip()]
    if csp:
        add("csp","info","Enforced CSP present; policy effectiveness needs manual review.","Review actual directives, script sources, nonces/hashes and application behavior.")
    elif first("content-security-policy-report-only"):
        add("csp","warning","CSP report-only policy does not enforce restrictions.","Test a suitable policy before enabling enforcement.")
    else:
        add("csp","warning","No enforced Content Security Policy observed.","For HTML pages, design CSP for application needs.")
    xfo = [v.lower() for v in headers.get("x-frame-options", [])]
    frame = [d.get("frame-ancestors") for d in csp if "frame-ancestors" in d]
    if any(v and ("*" not in v) for v in frame) or (len(xfo)==1 and xfo[0] in {"deny","sameorigin"}):
        add("framing","pass","A framing restriction is present; verify it matches intended embedding.")
    else:
        add("framing","warning","No clearly restrictive frame policy observed.","Use suitable CSP frame-ancestors; X-Frame-Options can help legacy browsers.")
    if first("x-content-type-options").lower()=="nosniff":
        add("nosniff","pass","X-Content-Type-Options nosniff observed.")
    else:
        add("nosniff","warning","nosniff missing or not recognized.","Send X-Content-Type-Options: nosniff with accurate Content-Type.")
    ref=first("referrer-policy").lower()
    if ref and ref.split(",")[-1].strip() in {"no-referrer","same-origin","strict-origin","strict-origin-when-cross-origin","origin","origin-when-cross-origin"}:
        add("referrer","pass","A recognized referrer policy is present.")
    elif ref:
        add("referrer","warning","Referrer policy may be permissive or unrecognized.","Review the final supported policy for privacy.")
    else:
        add("referrer","info","No explicit Referrer-Policy; modern browser defaults may apply.","Consider strict-origin-when-cross-origin or a stricter policy.")
    add("permissions","info","Permissions-Policy "+("present." if first("permissions-policy") else "not observed."),"Review camera, microphone and location policies if relevant.")
    cookies=headers.get("set-cookie", [])
    if cookies:
        missing_secure=missing_httponly=missing_samesite=none_insecure=0
        for cookie in cookies:
            attributes={}
            for part in cookie.split(";")[1:]:
                name, _, value = part.strip().partition("=")
                attributes[name.lower()] = value.strip().lower()
            missing_secure += "secure" not in attributes
            missing_httponly += "httponly" not in attributes
            missing_samesite += attributes.get("samesite") not in {"lax","strict","none"}
            none_insecure += attributes.get("samesite")=="none" and "secure" not in attributes
        for key, count, guidance in [
            ("cookie_secure",missing_secure,"Add Secure to sensitive cookies on HTTPS."),
            ("cookie_httponly",missing_httponly,"Add HttpOnly to session cookies that scripts do not need."),
            ("cookie_samesite",missing_samesite,"Choose an explicit SameSite value that matches cross-site needs."),
            ("cookie_samesite_none",none_insecure,"SameSite=None cookies should also set Secure.")]:
            add(key,"warning" if count else "pass",f"{count}/{len(cookies)} observed cookies need review for this attribute.",guidance if count else "")
    else:
        add("cookies","info","No Set-Cookie headers observed; cookie configuration not assessed.")
    if "server" in headers or "x-powered-by" in headers:
        add("disclosure","info","Server/framework identification header present; values omitted.","Remove unnecessary version disclosures as appropriate.")
    if 300 <= status < 400:
        location=first("location")
        if location:
            try:
                redirected=urlsplit(urljoin(target,location))
                safe=redirected.scheme=="https"
                add("redirect","info" if safe else "warning","Redirect observed to "+("HTTPS." if safe else "a non-HTTPS destination.")+" Destination not followed or saved.","Check the intended destination separately if authorized.")
            except ValueError:
                add("redirect","warning","Redirect destination could not be parsed; not followed.")
        else:
            add("redirect","info","Redirect status without a Location header.")
    if status >= 400:
        add("response_status","info",f"HTTP status {status}; findings describe this response only.","Check your intended public route or authorized test account separately.")
    return f

def audit(url, timeout=8.0, allow_http=False, ca_file=None):
    p, port=parse_target(url,allow_http)
    report={"schema":SCHEMA,"target":url,"timestamp_utc":datetime.now(timezone.utc).isoformat(),"status":None,"tls":None,"findings":[]}
    findings=[]
    scheme=p.scheme
    context=ssl.create_default_context(cafile=ca_file) if scheme=="https" else None
    conn=(http.client.HTTPSConnection(p.hostname,port,timeout=timeout,context=context) if context else http.client.HTTPConnection(p.hostname,port,timeout=timeout))
    try:
        conn.connect()
        if context:
            sock=conn.sock
            cert=sock.getpeercert()
            cipher=sock.cipher()
            expiry=cert.get("notAfter")
            days=math.floor((ssl.cert_time_to_seconds(expiry)-datetime.now(timezone.utc).timestamp())/86400) if expiry else None
            report["tls"]={"verified":True,"protocol":sock.version(),"cipher":cipher[0] if cipher else None,"expires_utc":datetime.fromtimestamp(ssl.cert_time_to_seconds(expiry),timezone.utc).isoformat() if expiry else None,"days_remaining":days}
            findings.append(Finding("tls_validation","pass","Certificate chain and hostname validated using the configured trust store."))
            if days is not None:
                findings.append(Finding("certificate_expiry","warning" if days<30 else "pass",f"Certificate expires in {days} day(s).","Plan renewal" if days<30 else ""))
            if report["tls"]["protocol"] not in {"TLSv1.2","TLSv1.3"}:
                findings.append(Finding("tls_version","warning","Negotiated TLS protocol is outside 1.2/1.3.","Review server TLS configuration."))
            else:
                findings.append(Finding("tls_version","pass","Negotiated TLS 1.2 or 1.3. Other enabled protocols were not tested."))
        else:
            findings.append(Finding("transport","warning","Plain HTTP is unencrypted.","Serve sensitive pages over HTTPS."))
        path=quote(p.path or "/",safe="/:@!$&'()*+,;=-._~%")
        conn.request("GET",path,headers={"User-Agent":"WebGuard-Audit","Accept":"text/html,*/*;q=0.1","Connection":"close"})
        response=conn.getresponse()
        report["status"]=response.status
        findings.extend(check_headers(header_map(response.getheaders()),scheme=="https",response.status,url))
        response.close() # Never inspect or download response body.
    except ssl.SSLCertVerificationError:
        report["tls"]={"verified":False}
        findings.append(Finding("tls_validation","fail","TLS certificate or hostname verification failed. No unverified request attempted.","Review certificate chain, expiration, trust and hostname."))
    except (ssl.SSLError, OSError, http.client.HTTPException):
        findings.append(Finding("connection","fail","Unable to complete the authorized request.","Check DNS, reachability, TLS, timeout and the intended port."))
    finally:
        conn.close()
    report["findings"]=[asdict(x) for x in findings]
    return report

def compare(previous,current):
    if previous.get("schema") != SCHEMA or previous.get("target") != current.get("target"):
        raise ValueError("Baseline must have matching schema and exact target.")
    if previous.get("status") is None or current.get("status") is None:
        raise ValueError("Both baseline and current audit need an HTTP response before comparison.")
    old={x["check"]:x["level"] for x in previous["findings"]}
    new={x["check"]:x["level"] for x in current["findings"]}
    return [{"check":k,"before":old.get(k),"after":new.get(k)} for k in sorted(old.keys()|new.keys()) if old.get(k)!=new.get(k)]

def format_text(report):
    lines=["WebGuard Audit","Target: "+report["target"],"HTTP status: "+str(report["status"]),"UTC: "+report["timestamp_utc"]]
    if report["tls"] and report["tls"].get("verified"):
        lines.append(f"TLS: {report['tls']['protocol']} | Certificate days left: {report['tls']['days_remaining']}")
    lines.append("")
    for f in report["findings"]:
        lines.append(f"[{f['level'].upper():7}] {f['check']}: {f['message']}")
        if f["guidance"]:
            lines.append("          "+f["guidance"])
    if "changes" in report:
        lines.append("\nBaseline changes:")
        for c in report["changes"]:
            lines.append(f"  {c['check']}: {c['before']} -> {c['after']}")
        if not report["changes"]:
            lines.append("  No finding-level changes.")
    lines.append("\nThis is a point-in-time configuration review, not a vulnerability or compliance verdict.")
    return "\n".join(lines)

def load_offline_report(path: Path):
    """Read a WebGuard JSON report without connecting to any host."""
    if path.stat().st_size > 2_000_000:
        raise ValueError("Report exceeds the 2 MB offline review limit.")
    with path.open(encoding="utf-8") as f:
        data=json.load(f)
    if not isinstance(data,dict) or data.get("schema")!=SCHEMA:
        raise ValueError("Unsupported WebGuard report schema.")
    def safe(value,limit=1000):
        if not isinstance(value,str):
            raise ValueError("Invalid report text field.")
        return "".join(c if c.isprintable() else " " for c in value)[:limit]
    target=safe(data.get("target"),2048)
    parse_target(target,True)
    status=data.get("status")
    if status is not None and (type(status) is not int or not 100<=status<=599):
        raise ValueError("Invalid HTTP status.")
    tls=data.get("tls")
    if tls is not None:
        if not isinstance(tls,dict) or type(tls.get("verified")) is not bool:
            raise ValueError("Invalid TLS record.")
        if tls["verified"]:
            days=tls.get("days_remaining")
            if days is not None and type(days) is not int:
                raise ValueError("Invalid certificate duration.")
            tls={"verified":True,"protocol":safe(tls.get("protocol") or "Unknown"),"cipher":safe(tls.get("cipher") or "Unknown"),"expires_utc":safe(tls.get("expires_utc") or "Unknown"),"days_remaining":days}
        else:
            tls={"verified":False}
    entries=data.get("findings")
    if not isinstance(entries,list) or len(entries)>500:
        raise ValueError("Invalid findings list.")
    findings=[]
    for x in entries:
        if not isinstance(x,dict) or x.get("level") not in LEVELS:
            raise ValueError("Invalid finding level.")
        findings.append({"check":safe(x.get("check"),120),"level":x["level"],"message":safe(x.get("message")),"guidance":safe(x.get("guidance",""))})
    return {"schema":SCHEMA,"target":target,"timestamp_utc":safe(data.get("timestamp_utc","Unknown"),80),"status":status,"tls":tls,"findings":findings}

def offline_review(argv):
    parser=argparse.ArgumentParser(prog="webguard review",description="Offline mode: read or compare saved local WebGuard JSON reports, without network access.")
    parser.add_argument("report",type=Path)
    parser.add_argument("--baseline",type=Path,help="Optional older local report for the same target.")
    parser.add_argument("--json",action="store_true",help="Return a sanitized JSON report.")
    args=parser.parse_args(argv)
    try:
        report=load_offline_report(args.report)
        if args.baseline:
            report["changes"]=compare(load_offline_report(args.baseline),report)
        print(json.dumps(report,indent=2,ensure_ascii=True) if args.json else "OFFLINE MODE — no network request made.\n"+format_text(report))
        return 0
    except (OSError,ValueError,KeyError,TypeError):
        print("Error: cannot review this local report. Check format, target and path.",file=sys.stderr)
        return 2

def main(argv=None):
    argv=list(sys.argv[1:] if argv is None else argv)
    if argv and argv[0]=="review":
        return offline_review(argv[1:])
    parser=argparse.ArgumentParser(prog="webguard",description="Read-only security headers and verified TLS review for one authorized URL.",formatter_class=argparse.RawDescriptionHelpFormatter,epilog="""Examples:
  python3 webguard.py https://your-site.example --authorized
  python3 webguard.py https://your-site.example --authorized --output report.json
  python3 webguard.py https://your-site.example --authorized --baseline report.json --json
  python3 webguard.py http://your-site.example --authorized --allow-http
  python3 webguard.py review report.json --baseline baseline.json
Review mode works offline and makes no network request.
Only test systems you own or have explicit permission to review.""")
    argv=list(sys.argv[1:] if argv is None else argv)
    if argv == ["help"] or not argv:
        argv=["--help"]
    parser.add_argument("url",help="Full authorized URL, normally https://")
    parser.add_argument("--authorized",action="store_true",help="Confirm ownership or explicit authorization for this target (required).")
    parser.add_argument("--allow-http",action="store_true",help="Explicitly allow a plain HTTP request for redirect review.")
    parser.add_argument("--timeout",type=float,default=8.0,help="Socket timeout in seconds (0.5–30).")
    parser.add_argument("--ca-file",help="Optional trusted CA PEM file for your authorized environment.")
    parser.add_argument("--json",action="store_true",help="Print JSON instead of readable text.")
    parser.add_argument("--output",type=Path,help="Write JSON to a new file (never overwrites).")
    parser.add_argument("--baseline",type=Path,help="Compare against a prior JSON report for the exact URL.")
    parser.add_argument("--fail-on",choices=("warning","fail"),default="fail",help="Exit 1 at or above this severity.")
    args=parser.parse_args(argv)
    if not args.authorized:
        parser.error("Provide --authorized only when you own the target or have permission.")
    if not 0.5<=args.timeout<=30:
        parser.error("--timeout must be between 0.5 and 30 seconds.")
    try:
        parse_target(args.url,args.allow_http)
        if args.output and args.output.exists():
            raise ValueError("Output already exists; choose a new file.")
        baseline=None
        if args.baseline:
            with args.baseline.open(encoding="utf-8") as f:
                baseline=json.load(f)
            if not isinstance(baseline,dict) or baseline.get("schema")!=SCHEMA or baseline.get("target")!=args.url:
                raise ValueError("Baseline must have matching schema and exact target.")
        report=audit(args.url,args.timeout,args.allow_http,args.ca_file)
        if baseline is not None:
            report["changes"]=compare(baseline,report)
        encoded=json.dumps(report,indent=2,ensure_ascii=True)
        if args.output:
            with args.output.open("x",encoding="utf-8") as f:
                f.write(encoded+"\n")
        print(encoded if args.json else format_text(report))
        return int(any(LEVELS[x["level"]]>=LEVELS[args.fail_on] for x in report["findings"]))
    except (ValueError,OSError,KeyError,TypeError) as err:
        print("Error: "+str(err).replace("\n"," ")[:240],file=sys.stderr)
        return 2

if __name__=="__main__":
    raise SystemExit(main())
