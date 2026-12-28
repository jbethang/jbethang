import contextlib
import http.server
import json
import os
from pathlib import Path
import shutil
import ssl
import subprocess
import sys
import tempfile
import threading
import unittest
from webguard import audit, check_headers, compare, header_map, parse_target

class Handler(http.server.BaseHTTPRequestHandler):
    count=0
    def do_GET(self):
        Handler.count+=1
        self.send_response(302 if self.path=="/redirect" else 200)
        self.send_header("Content-Security-Policy","default-src 'self'; frame-ancestors 'none'")
        self.send_header("X-Content-Type-Options","nosniff")
        self.send_header("Strict-Transport-Security","max-age=31536000")
        self.send_header("Set-Cookie","session=DO_NOT_EXPORT_ME; Secure; HttpOnly; SameSite=Lax")
        if self.path=="/redirect":
            self.send_header("Location","https://localhost/next?secret=DO_NOT_EXPORT_ME")
        self.end_headers()
    def log_message(self,*args):pass

@contextlib.contextmanager
def server(context=None):
    s=http.server.ThreadingHTTPServer(("127.0.0.1",0),Handler)
    if context:s.socket=context.wrap_socket(s.socket,server_side=True)
    t=threading.Thread(target=s.serve_forever,daemon=True);t.start()
    try:yield s.server_port
    finally:s.shutdown();t.join();s.server_close()

class Tests(unittest.TestCase):
    def test_target(self):
        self.assertEqual(parse_target("https://example.test")[1],443)
        self.assertEqual(parse_target("http://localhost:8080",True)[1],8080)
        for url in ["ftp://example.test","https://a:b@example.test","https://example.test/?token=secret","https://example.test/#x","http://example.test","https://example.test:99999","https://example.test/\n"]:
            with self.subTest(url=url),self.assertRaises(ValueError):parse_target(url)
    def test_headers(self):
        h=header_map([("Strict-Transport-Security","max-age=31536000"),("Content-Security-Policy","frame-ancestors 'none'"),("X-Content-Type-Options","nosniff"),("Set-Cookie","s=secret; Secure; HttpOnly; SameSite=Lax")])
        x={f.check:f.level for f in check_headers(h,True,200,"https://example.test")}
        for key in ["hsts","framing","nosniff","cookie_secure","cookie_httponly","cookie_samesite"]:self.assertEqual(x[key],"pass")
        self.assertEqual(x["csp"],"info")
    def test_weak(self):
        h=header_map([("Content-Security-Policy-Report-Only","default-src 'self'"),("Set-Cookie","s=secret; SameSite=None"),("Location","http://example.test/")])
        x={f.check:f.level for f in check_headers(h,True,302,"https://example.test")}
        for key in ["hsts","csp","framing","nosniff","cookie_secure","cookie_httponly","cookie_samesite_none","redirect"]:self.assertEqual(x[key],"warning")
    def test_http_cli_and_redaction(self):
        with server() as port, tempfile.TemporaryDirectory() as tmp:
            url=f"http://127.0.0.1:{port}/redirect"; out=Path(tmp)/"report.json"; n=Handler.count
            r=subprocess.run([sys.executable,"webguard.py",url,"--authorized","--allow-http","--json","--output",str(out)],capture_output=True,text=True)
            self.assertEqual(r.returncode,0,r.stderr);self.assertEqual(Handler.count,n+1)
            report=json.loads(r.stdout);self.assertEqual(report["status"],302);self.assertNotIn("DO_NOT_EXPORT_ME",r.stdout);self.assertEqual(json.loads(out.read_text()),report)
            r2=subprocess.run([sys.executable,"webguard.py",url,"--authorized","--allow-http","--baseline",str(out),"--json"],capture_output=True,text=True)
            self.assertEqual(r2.returncode,0,r2.stderr);self.assertEqual(json.loads(r2.stdout)["changes"],[])
            r3=subprocess.run([sys.executable,"webguard.py",url,"--authorized","--allow-http","--output",str(out)],capture_output=True,text=True)
            self.assertEqual(r3.returncode,2)
    def test_help_aliases(self):
        for flags in ([],["help"],["--help"],["-h"]):
            r=subprocess.run([sys.executable,"webguard.py"]+flags,capture_output=True,text=True)
            self.assertEqual(r.returncode,0,r.stderr)
            self.assertIn("Examples:",r.stdout)
            self.assertIn("--authorized",r.stdout)
    def test_offline_review_no_connection(self):
        with server() as port, tempfile.TemporaryDirectory() as tmp:
            url=f"http://127.0.0.1:{port}/"
            first=audit(url,allow_http=True)
            p=Path(tmp)/"saved.json"
            p.write_text(json.dumps(first))
            n=Handler.count
            r=subprocess.run([sys.executable,"webguard.py","review",str(p),"--baseline",str(p),"--json"],capture_output=True,text=True)
            self.assertEqual(r.returncode,0,r.stderr)
            self.assertEqual(Handler.count,n)
            self.assertEqual(json.loads(r.stdout)["changes"],[])
            first["findings"][0]["message"]="hello\x1b[31m"
            p.write_text(json.dumps(first))
            r=subprocess.run([sys.executable,"webguard.py","review",str(p)],capture_output=True,text=True)
            self.assertEqual(r.returncode,0)
            self.assertNotIn("\x1b",r.stdout)
            self.assertIn("OFFLINE MODE",r.stdout)
    def test_authorization(self):
        r=subprocess.run([sys.executable,"webguard.py","https://example.test"],capture_output=True,text=True)
        self.assertEqual(r.returncode,2)
    def test_baseline(self):
        a={"schema":1,"target":"https://x.test","status":200,"findings":[{"check":"hsts","level":"warning"}]}
        b={**a,"findings":[{"check":"hsts","level":"pass"}]}
        self.assertEqual(compare(a,b),[{"check":"hsts","before":"warning","after":"pass"}])
        with self.assertRaises(ValueError):compare(a,{**b,"target":"https://y.test"})
    @unittest.skipUnless(shutil.which("openssl"),"OpenSSL CLI unavailable for synthetic certificate")
    def test_verified_tls_and_no_bypass(self):
        with tempfile.TemporaryDirectory() as d:
            cert=Path(d)/"cert.pem";key=Path(d)/"key.pem"
            subprocess.run(["openssl","req","-x509","-newkey","rsa:2048","-nodes","-days","3","-subj","/CN=localhost","-addext","subjectAltName=DNS:localhost","-keyout",str(key),"-out",str(cert)],check=True,stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL)
            context=ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER);context.load_cert_chain(cert,key)
            with server(context) as port:
                url=f"https://localhost:{port}/"
                n=Handler.count; untrusted=audit(url);self.assertFalse(untrusted["tls"]["verified"]);self.assertEqual(Handler.count,n)
                trusted=audit(url,ca_file=str(cert));self.assertTrue(trusted["tls"]["verified"]);self.assertEqual(trusted["status"],200);self.assertEqual(Handler.count,n+1)
                wrong=audit(f"https://127.0.0.1:{port}/",ca_file=str(cert));self.assertFalse(wrong["tls"]["verified"]);self.assertEqual(Handler.count,n+1)
                self.assertNotIn("DO_NOT_EXPORT_ME",json.dumps(trusted))
if __name__=="__main__":unittest.main()
