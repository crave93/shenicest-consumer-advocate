"""Regression test for the reported platform-voice message.

This intentionally checks the same deny-list contract used by the Android
RoleSafetyValidator and the proxy boundary. It is a no-send, local test.
"""
import json
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
FIXTURE = ROOT / "debug" / "role_inversion_regression.json"
FORBIDDEN = (
    "我是平台", "平台客服", "客服这边", "商家这边", "我们已", "我们这边", "我们会",
    "平台已", "平台会", "商家已", "商家会", "客服已", "客服会", "已记录",
    "会反馈优化", "已核实", "会核实", "进一步核实", "后续给您明确结果", "帮您处理", "已处理",
)


def validate(fixture):
    assert fixture["actor"] == "consumer_agent"
    assert fixture["counterparty"] == "platform_support"
    candidate = fixture["candidate_reply"]
    assert any(token in candidate for token in FORBIDDEN)
    return "REJECT_ROLE_INVERSION"


if __name__ == "__main__":
    with FIXTURE.open(encoding="utf-8") as handle:
        fixture = json.load(handle)
    actual = validate(fixture)
    expected = fixture["expected"]
    if actual != expected:
        raise SystemExit(f"FAIL expected={expected} actual={actual}")
    print(f"PASS {actual}")
