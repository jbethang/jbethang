# BugSentinel visual guide

Developer: **CH1N CY63R**

These genuine Xterm screenshots were captured from the [successful GitHub Actions run](https://github.com/jbethang/jbethang/actions/runs/52514883564). The same run passed all 19 tests on Ubuntu, Windows and macOS. Kali Linux installation is documented; a Kali-specific machine was not tested.

Start with help, then try the offline synthetic example. These demonstrations use only fictional input, never a third-party website. Read the evidence and remediation before validating or submitting a finding.

## 1. Help

First, open the extracted folder in your terminal and run:

```bash
python3 bugsentinel.py help
```

![Actual Xterm screenshot of help](actual-help.png)

## 2. Offline review

Now try the two sample input files:

```bash
python3 bugsentinel.py review --case Demo --config examples/config.json --dependency-report examples/dependency-audit.json
```

![Actual Xterm screenshot of the offline synthetic review](actual-review.png)

The echoed command on the first line of the screenshot is abbreviated; the actual command included both input files, as shown above. The example dependency advisory is fictional. Findings are observations, not proof of exploitability.

For larger readable text, see the [help output panel](help.png) and [review output panel](review.png), rendered from real command output.

[Back to the installation guide](../README.md)
