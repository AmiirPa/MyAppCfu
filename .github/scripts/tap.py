#!/usr/bin/env python3
"""Tap the first on-screen node whose text or content-desc matches the given label.

usage: tap.py LABEL [--contains] [--index N] [--long] [--id]
  --id: LABEL is a Compose testTag (exposed as resource-id via testTagsAsResourceId in Minimal).
Exits 0 even when nothing matched (prints a warning) so the capture run continues.
"""
import re
import subprocess
import sys
import xml.etree.ElementTree as ET


def dump():
    subprocess.run(["adb", "shell", "uiautomator", "dump", "/sdcard/ui.xml"], capture_output=True)
    out = subprocess.run(["adb", "exec-out", "cat", "/sdcard/ui.xml"], capture_output=True).stdout
    return ET.fromstring(out.decode("utf-8", "ignore") or "<hierarchy/>")


def main():
    args = sys.argv[1:]
    if not args:
        return
    label = args[0]
    contains = "--contains" in args
    by_id = "--id" in args
    index = 0
    if "--index" in args:
        index = int(args[args.index("--index") + 1])
    try:
        root = dump()
    except Exception as e:  # noqa
        print(f"WARN dump failed: {e}")
        return
    matches = []
    for node in root.iter("node"):
        t = (node.get("text") or "").strip()
        d = (node.get("content-desc") or "").strip()
        rid = (node.get("resource-id") or "").strip()
        if by_id:
            ok = rid == label or rid.endswith(":id/" + label) or rid.endswith("/" + label)
        else:
            ok = (label in t or label in d) if contains else (t == label or d == label)
        if ok:
            b = node.get("bounds") or ""
            m = re.findall(r"\d+", b)
            if len(m) == 4:
                x1, y1, x2, y2 = map(int, m)
                if x2 > x1 and y2 > y1:
                    matches.append(((x1 + x2) // 2, (y1 + y2) // 2))
    if len(matches) <= index:
        print(f"WARN no match for '{label}' (found {len(matches)})")
        return
    x, y = matches[index]
    print(f"tap '{label}' at {x},{y}")
    subprocess.run(["adb", "shell", "input", "tap", str(x), str(y)])


if __name__ == "__main__":
    main()
