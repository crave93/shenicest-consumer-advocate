import argparse, json
from pathlib import Path
from engine.engine import CaseEngine
from engine.scenario import load_scenarios

def run(scenario_id="dev_smoke_long", max_turns=50, seed=42, log_path=None):
    engine = CaseEngine(load_scenarios(Path(__file__).parents[1] / "scenarios"))
    session = engine.start(scenario_id, "autoplay", seed, max_turns)
    for _ in range(max_turns + 2):
        engine.send(session, "我仍然没有得到具体解决，请给出现在就能执行的处理方案。")
        if session.terminal: break
    if log_path:
        p = Path(log_path); p.parent.mkdir(parents=True, exist_ok=True)
        p.write_text("\n".join(json.dumps(e.to_dict(), ensure_ascii=False) for e in session.events) + "\n", encoding="utf-8")
    return session

if __name__ == "__main__":
    ap = argparse.ArgumentParser(); ap.add_argument("--scenario", default="dev_smoke_long"); ap.add_argument("--max-turns", type=int, default=50); ap.add_argument("--seed", type=int, default=42); ap.add_argument("--log", default="logs/autoplay.jsonl"); a = ap.parse_args()
    s = run(a.scenario, a.max_turns, a.seed, a.log); print(json.dumps(s.summary().__dict__, ensure_ascii=False, indent=2))
