"""Fictional HTTPS fixture, bound only to the local loopback interface."""
import http.server
import ssl
from pathlib import Path

class Fixture(http.server.BaseHTTPRequestHandler):
    def do_GET(self):
        self.send_response(200)
        self.send_header("Content-Type", "text/html; charset=utf-8")
        self.send_header("Content-Security-Policy", "default-src 'self'; frame-ancestors 'none'")
        self.send_header("X-Content-Type-Options", "nosniff")
        self.send_header("Set-Cookie", "demo=synthetic; Secure; HttpOnly; SameSite=Lax")
        self.end_headers()
    def log_message(self, *args):
        pass

s=http.server.ThreadingHTTPServer(("127.0.0.1",0), Fixture)
ctx=ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
ctx.load_cert_chain("demo-cert.pem","demo-key.pem")
s.socket=ctx.wrap_socket(s.socket, server_side=True)
Path("demo-port.txt").write_text(str(s.server_port))
s.serve_forever()
