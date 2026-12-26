"""Smoke-test the signed APK using an isolated Android emulator."""
import re
import subprocess
import time
import xml.etree.ElementTree as ET

def adb(*args):
    return subprocess.check_output(["adb", *args], text=True, timeout=30)

def dump():
    adb("shell", "uiautomator", "dump", "/sdcard/thakhin-ui.xml")
    return ET.fromstring(adb("shell", "cat", "/sdcard/thakhin-ui.xml"))

def find(label=None, klass=None):
    for _ in range(8):
        root = dump()
        for n in root.iter("node"):
            if label is not None and label not in (n.get("text"), n.get("content-desc")):
                continue
            if klass and n.get("class") != klass:
                continue
            bounds = list(map(int, re.findall(r"\d+", n.get("bounds",""))))
            if len(bounds) == 4 and bounds[2] > bounds[0] and bounds[3] > bounds[1]:
                return n,bounds
        time.sleep(1)
    raise AssertionError(f"Could not find UI element: {label or klass}")

def tap(label=None, klass=None):
    node,b = find(label,klass)
    adb("shell","input","tap",str((b[0]+b[2])//2),str((b[1]+b[3])//2))
    time.sleep(.5)

# Use the bundled editor only; no real data or external messaging service is involved.
time.sleep(2)
tap("System keyboard")
tap(klass="android.widget.EditText")
tap("◌ေ")
tap("က")
tap("Space")
tap("🌐")
tap("a")
root=dump()
values=[n.get("text","") for n in root.iter("node") if n.get("class")=="android.widget.EditText"]
assert any("ကေ a" in s for s in values), f"Unexpected editor result: {values}"
print("Actual Android IME Myanmar composition and English language switch passed.")

# Test the two requested offline shortcut expansions in English mode.
tap('Space')
tap('h')
tap('i')
tap('Space')
tap('n')
tap('e')
tap('Space')
root=dump()
values=[n.get('text','') for n in root.iter('node') if n.get('class')=='android.widget.EditText']
assert any('hello နေကောင်းလား' in s for s in values), f'Shortcut failure: {values}'
print('Offline hi/ne shortcuts passed.')
