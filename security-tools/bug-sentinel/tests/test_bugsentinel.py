import unittest, tempfile, json
from pathlib import Path
import bugsentinel as b

class ReviewTests(unittest.TestCase):
    def test_config(self):
        self.assertEqual(len(b.config_findings({"debug":True,"secure_cookies":False,"http_only_cookies":True})),2)
    def test_empty_config(self):
        self.assertEqual(b.config_findings({"debug":False}),[])
    def test_invalid_boolean(self):
        with self.assertRaises(ValueError): b.config_findings({"debug":"true"})
    def test_no_secret_in_result(self):
        self.assertNotIn("supersecret", str(b.config_findings({"password":"supersecret","debug":True})))
    def test_pip_audit(self):
        data={"dependencies":[{"name":"demo","vulns":[{"id":"DEMO","fix_versions":["2"]}]}]}
        result=b.deps_findings(data)
        self.assertEqual(len(result),1)
        self.assertIn("2",result[0]["remediation"])
        self.assertIn("not established",result[0]["validation"])
    def test_npm(self):
        self.assertEqual(len(b.deps_findings({"vulnerabilities":{"demo":{"severity":"high"}}})),1)
    def test_invalid(self):
        with self.assertRaises(ValueError): b.deps_findings({"bad":1})
    def test_web_import(self):
        with tempfile.TemporaryDirectory() as d:
            file=Path(d)/"web.json"
            file.write_text(json.dumps({"schema":1,"target":"https://example.test","status":200,"timestamp_utc":"2026-01-01","tls":{"verified":True},"findings":[{"check":"hsts","level":"warning","message":"Missing HSTS","guidance":"Review HSTS"}]}))
            result=b.web_findings(file)
            self.assertEqual(len(result),1)
            self.assertEqual(result[0]["check"],"hsts")
    def test_report(self):
        report=b.report("Test",[],["configuration"])
        self.assertIn("does not establish",b.render(report))
    def test_cli_no_overwrite(self):
        with tempfile.TemporaryDirectory() as d:
            p=Path(d)/"config.json"; p.write_text('{"debug":true}')
            out=Path(d)/"out.json"
            args=["review","--case","lab","--config",str(p),"--json",str(out)]
            self.assertEqual(b.main(args),0)
            previous=out.read_bytes()
            self.assertEqual(b.main(args),2)
            self.assertEqual(out.read_bytes(),previous)
if __name__=="__main__": unittest.main()
