"""Fail-closed WebView observation fallback dry-run.

This is a Windows-side diagnostic companion for the APK screenshot path. It
never sends, taps, or treats a UI dump as Product Acceptance evidence.
"""
import json
import re
import subprocess
from datetime import datetime, timezone
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "debug" / "live_observation_webview_fallback.json"
SCREENSHOT = ROOT / "debug" / "webview_fallback_diagnostic.png"
ADB = r"C:\Users\wange\AppData\Local\Android\Sdk\platform-tools\adb.exe"
TARGET = "com.sankuai.meituan"


def adb(*args):
    return subprocess.run([ADB, *args], capture_output=True, text=True, encoding="utf-8", errors="replace", check=False).stdout


def main():
    focus = adb("shell", "dumpsys", "window")
    match = re.search(r"mCurrentFocus=.*?\su0\s([^/\s]+)", focus)
    package = match.group(1) if match else "unknown"
    screenshot = subprocess.run([ADB, "exec-out", "screencap", "-p"], capture_output=True, check=False)
    SCREENSHOT.write_bytes(screenshot.stdout)
    record = {
        "anchor": "CA-20260829-OUTCOME01",
        "mode": "DRY_RUN",
        "sent": False,
        "source": "diagnostic_adb_screenshot_not_apk_takeScreenshot",
        "foreground_package": package,
        "structured_messages": [],
        "latest_support_reply": None,
        "speaker": "unknown",
        "confidence": 0.0,
        "planner": {"status": "NOT_RUN"},
        "role_safety": {"allowed": False, "reason": "OBSERVATION_NOT_VERIFIED"},
        "status": "BLOCKED",
        "blocker": "FOREGROUND_NOT_MEITUAN" if package != TARGET else "OCR_PROVIDER_UNAVAILABLE",
        "timestamp": datetime.now(timezone.utc).isoformat(),
    }
    OUT.write_text(json.dumps(record, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps(record, ensure_ascii=False))
    return 1


if __name__ == "__main__":
    raise SystemExit(main())
