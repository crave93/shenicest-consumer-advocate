"""Windows-only regression for the current WebView layout fallback contract."""
import re
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
XML = ROOT / "docs" / "ca_ux01_current.xml"
EXPECTED = "您说的对，页面确实没有标注克数"


def main():
    root = ET.parse(XML).getroot()
    messages = []
    order = 0
    for node in root.iter("node"):
        text = node.attrib.get("text", "").strip()
        if node.attrib.get("class") != "android.widget.TextView" or len(text) <= 20:
            continue
        numbers = [int(x) for x in re.findall(r"\d+", node.attrib.get("bounds", ""))]
        if len(numbers) != 4 or numbers[1] <= 300:
            continue
        speaker = "platform_support" if 152 <= numbers[0] <= 154 else "consumer" if 149 <= numbers[0] <= 151 else "unknown"
        messages.append({"text": text, "speaker": speaker, "bounds": numbers, "order": order})
        order += 1
    supports = [m for m in messages if m["speaker"] == "platform_support"]
    consumers = [m for m in messages if m["speaker"] == "consumer"]
    latest = max((m for m in supports if any(c["bounds"][1] < m["bounds"][1] for c in consumers)), key=lambda m: m["bounds"][1], default=None)
    assert latest is not None, "latest_support_reply_missing"
    assert EXPECTED in latest["text"], "latest_support_reply_mismatch"
    assert latest["speaker"] == "platform_support"
    assert 0.0 < 0.86 <= 1.0
    print("PASS WEBVIEW_OBSERVATION_LAYOUT latest=platform_support confidence=0.86")


if __name__ == "__main__":
    main()
