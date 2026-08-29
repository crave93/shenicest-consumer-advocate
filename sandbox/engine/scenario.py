from pathlib import Path
from typing import Any
import yaml
REQUIRED={"scenario_id","title","description","source_status","initial_state","max_turns","terminal_states","states"}
def load_scenario(path: str|Path)->dict[str,Any]:
    data=yaml.safe_load(Path(path).read_text(encoding="utf-8")); missing=REQUIRED-set(data or {})
    if missing: raise ValueError(f"scenario missing fields: {sorted(missing)}")
    if data["source_status"] not in {"synthetic_dev_only","evidence_backed"}: raise ValueError("invalid source_status")
    if not isinstance(data["max_turns"],int) or data["max_turns"]<1: raise ValueError("max_turns must be positive")
    # Backward-compatible aliases are accepted, but only business outcomes are terminal.
    aliases={"RESOLVED":"RESOLVED_IN_PLATFORM","REAL_HUMAN":"HUMAN_AGENT","NEED_USER":"NEED_USER_EVIDENCE","DEAD_END":"PLATFORM_PATH_EXHAUSTED"}
    data["terminal_states"]=[aliases.get(x,x) for x in data["terminal_states"] if aliases.get(x,x) in {"RESOLVED_IN_PLATFORM","ESCALATION_READY","USER_CANCELLED"}]
    data.setdefault("states",{})
    data["states"].setdefault("PLATFORM_PATH_EXHAUSTED",{"rules":[]})
    data["states"].setdefault("BUILD_ESCALATION_PACKAGE",{"rules":[]})
    data["states"].setdefault("ESCALATION_READY",{"rules":[]})
    data["states"].setdefault("RESOLVED_IN_PLATFORM",{"rules":[]})
    data["states"].setdefault("USER_CANCELLED",{"rules":[]})
    data["states"].setdefault("RESUMING",{"rules":[]})
    data["response_templates"]=data.get("response_templates",{})
    data["response_templates"].setdefault("PLATFORM_PATH_EXHAUSTED","平台内路径已记录并准备整理升级包。")
    data["response_templates"].setdefault("BUILD_ESCALATION_PACKAGE","正在生成最小可行动升级包。")
    data["response_templates"].setdefault("ESCALATION_READY","升级包已就绪，包含事实、证据、已尝试路径和下一步行动指南。")
    data["response_templates"].setdefault("RESUMING","已恢复 Case，继续推进。")
    if not set(data["terminal_states"]).issubset(data["states"]): raise ValueError("terminal state absent")
    return data
def load_scenarios(directory):
    return {d["scenario_id"]:d for p in sorted(Path(directory).glob("*.yaml")) for d in [load_scenario(p)]}
