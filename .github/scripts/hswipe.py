#!/usr/bin/env python3
"""Horizontal swipe starting on the first node whose text/content-desc contains LABEL.

usage: hswipe.py LABEL [DX]   (DX > 0 = drag to the right; in RTL this reveals the next items)
Prints the node bounds before and after so the log shows whether the row actually moved.
"""
import re
import subprocess
import sys
import xml.etree.ElementTree as ET


def bounds(label):
    subprocess.run(["adb", "shell", "uiautomator", "dump", "/sdcard/ui.xml"], capture_output=True)
    out = subprocess.run(["adb", "exec-out", "cat", "/sdcard/ui.xml"], capture_output=True).stdout
    try:
        root = ET.fromstring(out.decode("utf-8", "ignore") or "<hierarchy/>")
    except Exception:
        return None
    for node in root.iter("node"):
        t = (node.get("text") or "") + " " + (node.get("content-desc") or "")
        if label in t:
            m = re.findall(r"\d+", node.get("bounds") or "")
            if len(m) == 4:
                return tuple(map(int, m))
    return None


def main():
    label = sys.argv[1]
    dx = int(sys.argv[2]) if len(sys.argv) > 2 else 600
    b = bounds(label)
    if not b:
        print(f"WARN hswipe: no node '{label}'")
        return
    y = (b[1] + b[3]) // 2
    x = max(60, min(1020, (b[0] + b[2]) // 2))
    x2 = max(40, min(1040, x + dx))
    subprocess.run(["adb", "shell", "input", "swipe", str(x), str(y), str(x2), str(y), "450"])
    after = bounds(label)
    print(f"HSWIPE '{label}' before={b} after={after} moved={b != after}")


if __name__ == "__main__":
    main()
