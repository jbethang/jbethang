#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
icon="App/Assets.xcassets/AppIcon.appiconset/AppIcon.png"
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
sips -s format jpeg -s formatOptions best -z 1024 1024 Resources/brand.png --out "$tmp/icon.jpg" >/dev/null
sips -s format png "$tmp/icon.jpg" --out "$icon" >/dev/null
xcodegen generate
