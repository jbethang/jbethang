import argparse
import unittest
from unittest.mock import patch
import netcheck


class NetCheckTests(unittest.TestCase):
    def test_hostname(self):
        self.assertEqual(netcheck.host_name("Example.ORG."), "example.org")
        self.assertEqual(netcheck.host_name("::1"), "::1")

    def test_bad_input(self):
        for item in ("https://example.org", "10.0.0.0/24", "*", "a,b", "a:80", ""):
            with self.subTest(item=item), self.assertRaises(argparse.ArgumentTypeError):
                netcheck.host_name(item)

    def test_real_local_dns(self):
        self.assertTrue(netcheck.dns_lookup("localhost"))

    @patch("netcheck.tls_check")
    @patch("netcheck.dns_lookup", return_value=["127.0.0.1"])
    def test_dns_only(self, dns, tls):
        report = netcheck.inspect("localhost", dns_only=True)
        self.assertEqual(report["status"], "ok")
        tls.assert_not_called()

    @patch("netcheck.tls_check", return_value={"expires_soon": True})
    @patch("netcheck.dns_lookup", return_value=["127.0.0.1"])
    def test_warning(self, dns, tls):
        self.assertEqual(netcheck.inspect("localhost")["status"], "warning")

    @patch("netcheck.tls_check", side_effect=OSError("certificate failed"))
    @patch("netcheck.dns_lookup", return_value=["127.0.0.1"])
    def test_error(self, dns, tls):
        result = netcheck.inspect("localhost")
        self.assertEqual(result["status"], "error")
        self.assertIn("certificate failed", result["error"])

    def test_timeout(self):
        self.assertEqual(netcheck.timeout_value("5"), 5)
        with self.assertRaises(argparse.ArgumentTypeError):
            netcheck.timeout_value("0")


if __name__ == "__main__":
    unittest.main()
