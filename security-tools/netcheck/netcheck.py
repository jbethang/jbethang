#!/usr/bin/env python3
"""NetCheck: single-host DNS and TLS health check."""
import argparse
import datetime as dt
import ipaddress
import json
import re
import socket
import ssl
import sys

VERSION = "1.0.0"


def host_name(value):
    value = value.strip().rstrip(".")
    try:
        return str(ipaddress.ip_address(value))
    except ValueError:
        pass
    try:
        host = value.encode("idna").decode("ascii").lower()
    except UnicodeError as error:
        raise argparse.ArgumentTypeError("Invalid hostname") from error
    if not host or len(host) > 253 or not all(
        re.fullmatch(r"[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?", part)
        for part in host.split(".")
    ):
        raise argparse.ArgumentTypeError("Specify one hostname or IP, not a URL, list or CIDR")
    return host


def dns_lookup(host):
    entries = socket.getaddrinfo(host, 443, family=socket.AF_UNSPEC,
                                 type=socket.SOCK_STREAM)
    return sorted({entry[4][0] for entry in entries})


def tls_check(host, timeout):
    context = ssl.create_default_context()
    context.minimum_version = ssl.TLSVersion.TLSv1_2
    with socket.create_connection((host, 443), timeout=timeout) as tcp:
        with context.wrap_socket(tcp, server_hostname=host) as conn:
            cert = conn.getpeercert()
            expiry = dt.datetime.fromtimestamp(
                ssl.cert_time_to_seconds(cert["notAfter"]), tz=dt.timezone.utc)
            remaining = (expiry - dt.datetime.now(dt.timezone.utc)).total_seconds() / 86400
            cipher = conn.cipher()
            return {"verified": True, "tls_version": conn.version(),
                    "cipher": cipher[0] if cipher else None,
                    "expires_utc": expiry.isoformat(),
                    "days_remaining": int(remaining),
                    "expires_soon": remaining < 30}


def inspect(host, timeout=5.0, dns_only=False):
    result = {"host": host, "dns_addresses": [], "tls": None, "status": "ok"}
    try:
        result["dns_addresses"] = dns_lookup(host)
        if not result["dns_addresses"]:
            raise OSError("No DNS addresses returned")
        if not dns_only:
            result["tls"] = tls_check(host, timeout)
            if result["tls"]["expires_soon"]:
                result["status"] = "warning"
    except (OSError, ValueError) as error:
        result["status"] = "error"
        result["error"] = str(error)
    return result


def timeout_value(value):
    try:
        seconds = float(value)
    except ValueError as error:
        raise argparse.ArgumentTypeError("Timeout must be numeric") from error
    if not 1 <= seconds <= 15:
        raise argparse.ArgumentTypeError("Timeout must be 1–15 seconds")
    return seconds


def run(argv=None):
    parser = argparse.ArgumentParser(description="Single-host DNS and HTTPS TLS certificate health check")
    parser.add_argument("--version", action="version", version=VERSION)
    parser.add_argument("host", type=host_name, help="A hostname or IP you own or have permission to inspect")
    parser.add_argument("--dns-only", action="store_true", help="Resolve the host; do not connect to HTTPS")
    parser.add_argument("--timeout", type=timeout_value, default=5, help="TCP/TLS timeout in seconds")
    parser.add_argument("--json", action="store_true", help="Print structured JSON instead of text")
    args = parser.parse_args(argv)
    result = inspect(args.host, args.timeout, args.dns_only)
    if args.json:
        print(json.dumps(result, indent=2))
    else:
        print(f"[NETCHECK] {result['host']}")
        print("[DNS]", ", ".join(result["dns_addresses"]) or "No addresses")
        if result["tls"]:
            info = result["tls"]
            print(f"[TLS] {info['tls_version']} | verified certificate | {info['cipher']}")
            print(f"[EXPIRY] {info['expires_utc']} | {info['days_remaining']} days remaining")
        if "error" in result:
            print(f"[ERROR] {result['error']}")
        print(f"[STATUS] {result['status'].upper()}")
    return {"ok": 0, "warning": 1, "error": 2}[result["status"]]


if __name__ == "__main__":
    sys.exit(run())
