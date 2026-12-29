#!/usr/bin/env python3
"""BugSentinel — authorized security review and evidence reporting."""
import argparse, json, re, sys
from pathlib import Path
from datetime import datetime, timezone
import webguard

MAX_BYTES = 4 * 1024 * 1024
AUTHOR = "CH1N CY63R"
def read_json(path):
    with Path(path).open("rb") as f:
        raw = f.read(MAX_BYTES + 1)
    if len(raw) > MAX_BYTES: raise ValueError("Input exceeds 4 MiB.")
    return json.loads(raw)
def clean(value, n=250):
    if not isinstance(value, str): raise ValueError("Expected text.")
    return re.sub(r"[\x00-\x1f\x7f-\x9f]", " ", value)[:n].strip()
def finding(check, severity, evidence, remediation, source):
    return dict(check=check, severity=severity, evidence=evidence,
                remediation=remediation, source=source,
                validation="Observation; exploitability not established")
def config_findings(data):
    if not isinstance(data, dict): raise ValueError("Configuration snapshot must be a JSON object.")
    rules = {
        "debug": (True,"Debug mode enabled","Disable debugging in production; use private logs."),
        "secure_cookies": (False,"Secure cookies disabled","Set Secure for sensitive cookies over HTTPS."),
        "http_only_cookies": (False,"HttpOnly cookies disabled","Use HttpOnly for session cookies where appropriate."),
        "csrf_protection": (False,"CSRF protection disabled","Enable framework CSRF protection for state-changing browser requests."),
        "tls_verification": (False,"TLS verification disabled","Use verified TLS and a trusted CA bundle."),
        "directory_listing": (True,"Directory listing enabled","Disable directory listing unless deliberately public."),
        "default_admin_credentials": (True,"Default administrative credentials indicated","Rotate default credentials and use unique secrets and MFA."),
        "public_source_maps": (True,"Public source maps indicated","Review whether public source maps contain sensitive information."),
    }
    results = []
    for key,(unsafe,title,fix) in rules.items():
        if key not in data: continue
        if type(data[key]) is not bool: raise ValueError(f"{key} must be true or false.")
        if data[key] is unsafe:
            results.append(finding(title,"review",f"Supplied configuration snapshot: {key}={str(unsafe).lower()}",fix,"local configuration snapshot"))
    return results
def web_findings(path):
    data = webguard.load_offline_report(path)
    return [finding(x["check"], "review",
                    clean(x["message"]), clean(x["guidance"]), "WebGuard observation")
            for x in data["findings"] if x["level"] in ("warning","fail")]
def deps_findings(data):
    # Import a local npm audit or pip-audit JSON result; no external lookups.
    if not isinstance(data, dict): raise ValueError("Expected an audit JSON object.")
    out=[]
    if isinstance(data.get("dependencies"),list):
        for dep in data["dependencies"]:
            if not isinstance(dep,dict) or not isinstance(dep.get("vulns"),list): raise ValueError("Invalid pip-audit dependency.")
            for vuln in dep["vulns"]:
                if not isinstance(vuln,dict): raise ValueError("Invalid pip-audit advisory.")
                name=clean(dep.get("name","Unknown"),100)
                ident=clean(vuln.get("id","Unspecified advisory"),100)
                fixes=vuln.get("fix_versions",[])
                if not isinstance(fixes,list): raise ValueError("Invalid fix versions.")
                good=", ".join(clean(v,50) for v in fixes[:10])
                out.append(finding(f"{name}: {ident}","review","Imported dependency advisory; actual affected deployment not verified.",
                       f"Review advisory and update to a tested fixed release{': '+good if good else ''}.","local pip-audit report"))
    elif isinstance(data.get("vulnerabilities"),dict):
        for name, entry in data["vulnerabilities"].items():
            if not isinstance(entry,dict): raise ValueError("Invalid npm-audit advisory.")
            sev=entry.get("severity","unknown")
            sev=sev if sev in ("critical","high","moderate","low","info") else "unknown"
            out.append(finding(clean(name,100),"review",f"Imported npm audit severity: {sev}; deployment exposure not verified.",
                        "Review advisory and test a supported dependency update.","local npm audit report"))
    else: raise ValueError("Expected pip-audit JSON with dependencies or npm audit JSON with vulnerabilities.")
    return out
def report(scope, items, inputs):
    if not scope.strip(): raise ValueError("Provide a nonempty authorized project label.")
    if len(items)>500: raise ValueError("Too many findings; split reports into smaller cases.")
    return {"tool":"BugSentinel","developer":AUTHOR,"case":clean(scope,120),
            "timestamp_utc":datetime.now(timezone.utc).isoformat(),
            "inputs":inputs,"findings":items,"note":"Observations are not proof of exploitability. No exploit execution."}
def render(data):
    lines=["# BugSentinel — security review",f"Developer: {AUTHOR}",f"Case: {data['case']}",
           f"UTC: {data['timestamp_utc']}",f"Findings requiring review: {len(data['findings'])}",
           "Education and Purpose: use only for systems you own or are authorized to assess.",
           "Observations are not proof of exploitability. No exploit execution.",""]
    for i,x in enumerate(data["findings"],1):
        lines.extend([f"## {i}. {x['check']}",f"Priority: {x['severity']}",f"Source: {x['source']}",
                      f"Evidence: {x['evidence']}",f"Remediation: {x['remediation']}",f"Validation: {x['validation']}",""])
    if not data["findings"]: lines.append("No flagged observations in supplied inputs; this does not establish that the application is secure.")
    return "\n".join(lines)
def main(argv=None):
    argv=list(sys.argv[1:] if argv is None else argv)
    if argv and argv[0]=="web":
        if len(argv)==1: argv.append("--help")
        return webguard.main(argv[1:])
    p=argparse.ArgumentParser(prog="bugsentinel",description="BugSentinel | CH1N CY63R | Authorized, read-only security review.",epilog="Education and Purpose: authorized testing only. No exploit execution.")
    subs=p.add_subparsers(dest="cmd")
    subs.add_parser("web",help="Single authorized URL TLS and security header review (online)")
    rev=subs.add_parser("review",help="Offline evidence, software configuration and dependency report")
    rev.add_argument("--case",required=True,help="Authorized project / case label")
    rev.add_argument("--config",type=Path,help="Local JSON configuration snapshot")
    rev.add_argument("--web-report",type=Path,help="Local WebGuard JSON output")
    rev.add_argument("--dependency-report",type=Path,help="Local npm audit or pip-audit JSON")
    rev.add_argument("--json",type=Path,help="Write JSON to new file")
    rev.add_argument("--markdown",type=Path,help="Write Markdown to new file")
    if argv==["help"]: argv=["--help"]
    a=p.parse_args(argv)
    if a.cmd is None: p.print_help(); return 0
    try:
        if not any((a.config,a.web_report,a.dependency_report)): raise ValueError("Provide at least one review input.")
        if a.json and a.markdown and a.json.resolve()==a.markdown.resolve(): raise ValueError("Use different output paths.")
        for output in (a.json,a.markdown):
            if output and output.exists(): raise ValueError("Output already exists; choose a new file.")
        items=[]; sources=[]
        if a.config: items.extend(config_findings(read_json(a.config))); sources.append("configuration snapshot")
        if a.web_report: items.extend(web_findings(a.web_report)); sources.append("WebGuard report")
        if a.dependency_report: items.extend(deps_findings(read_json(a.dependency_report))); sources.append("dependency audit report")
        data=report(a.case,items,sources)
        for output, content in [(a.json,json.dumps(data,indent=2,ensure_ascii=False)),(a.markdown,render(data))]:
            if output:
                with output.open("x",encoding="utf-8") as f: f.write(content+"\n")
        print(render(data)); return 0
    except (OSError,ValueError,TypeError,KeyError) as e:
        print("Review could not complete:",clean(str(e)),file=sys.stderr); return 2
if __name__=="__main__": raise SystemExit(main())
