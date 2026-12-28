#!/usr/bin/env python3
"""Launch ShadowLens locally without a server or any external connection."""
from pathlib import Path
import argparse
import sys
import webbrowser

def main(argv=None):
    argv=list(sys.argv[1:] if argv is None else argv)
    if argv == ["help"]:
        argv=["--help"]
    parser=argparse.ArgumentParser(prog="shadowlens",description="Open the offline ethical pentest workspace in your browser.",epilog="Example: python3 shadowlens.py")
    parser.add_argument("--path",action="store_true",help="Print the local dashboard file URI without opening it.")
    args=parser.parse_args(argv)
    page=Path(__file__).resolve().with_name("index.html")
    if not page.is_file():
        parser.error("index.html is missing. Extract the complete ShadowLens ZIP.")
    if args.path:
        print(page.as_uri())
        return 0
    print(r"""
        /\____/\
       /  _  _  \
      |  / \/ \  |
      |  \_/\_/  |
       \  ====  /
        \______/
      S H A D O W L E N S
      Developer: CH1N CY63R
    """)
    print("Opening the local workspace. No server or internet connection is required.")
    if not webbrowser.open(page.as_uri(),new=2):
        print("Open this local file in your browser: "+page.as_uri())
    return 0

if __name__=="__main__":
    raise SystemExit(main())
