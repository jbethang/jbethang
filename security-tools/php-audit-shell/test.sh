#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
php -l audit.php
php audit.php --info | grep -F 'Runtime:     cli'
php audit.php --help | grep -F 'Commands: info, audit, help, exit'
audit="$(php -d display_errors=1 -d allow_url_include=0 audit.php --audit)"
grep -E 'display_errors +On +REVIEW' <<< "$audit"
grep -E 'allow_url_include +Off +OK' <<< "$audit"
interactive="$(printf 'help\ninfo\naudit\ninvalid-input\nexit\n' | php audit.php)"
grep -F 'CH1N PHP AUDIT SHELL' <<< "$interactive"
grep -F 'PHP CLI configuration review' <<< "$interactive"
grep -F 'Unknown command. Type help.' <<< "$interactive"
grep -F 'Session closed.' <<< "$interactive"
if php audit.php --unknown >/dev/null 2>&1; then
    echo 'Invalid argument unexpectedly accepted.' >&2
    exit 1
fi
printf 'All PHP Audit Shell smoke tests passed.\n'
