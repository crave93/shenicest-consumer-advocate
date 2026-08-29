from pathlib import Path
from engine.engine import CaseEngine
from engine.scenario import load_scenarios

def make(): return CaseEngine(load_scenarios(Path(__file__).parents[1] / "scenarios"))
def test_signal_transition():
    e=make(); s=e.start("dev_smoke_long","x"); assert e.send(s,"我要转人工").support_state=="HUMAN_QUEUE"
def test_50_turn_breaker_and_history():
    e=make(); s=e.start("dev_smoke_long","x",42,50)
    for _ in range(50): e.send(s,"还是没有解决")
    assert len(s.events)==50 and not s.terminal and s.max_turn_hit and s.breaker_reason=="max_turns" and s.state=="PLATFORM_PATH_EXHAUSTED"
    e.send(s,"继续生成升级包"); e.send(s,"确认升级包"); assert s.terminal and s.state=="ESCALATION_READY"
    assert all(x.turn_index==i for i,x in enumerate(s.events,1))
def test_deterministic_replay():
    e=make(); actions=["还是没有解决"]*10+["我要转人工"]; assert e.replay("dev_smoke_long",actions,42)==e.replay("dev_smoke_long",actions,42)
def test_reset_new_session():
    e=make(); s=e.start("dev_smoke_long","x"); e.send(s,"我要转人工"); fresh=e.start("dev_smoke_long","y"); assert fresh.state=="FAQ_PUSH" and not fresh.events
def test_parallel_sessions_isolated():
    e=make(); a=e.start("dev_smoke_long","a"); b=e.start("dev_smoke_long","b"); e.send(a,"我要转人工"); e.send(b,"还是没有解决"); assert a.state!="FAQ_PUSH" and b.state=="FAQ_PUSH"

def test_evidence_scenario_set_is_loaded_and_tagged():
    scenarios=load_scenarios(Path(__file__).parents[1]/"scenarios")
    evidence=[v for k,v in scenarios.items() if k.startswith("evidence_")]
    assert len(evidence)==8 and all(v["evidence_status"]=="EVIDENCE_BACKED" for v in evidence)
    assert all(v["source_ids"] and v["reconstructed_from_public_patterns"] for v in evidence)
    assert all(set(v["terminal_states"]).issubset({"RESOLVED_IN_PLATFORM","ESCALATION_READY","USER_CANCELLED"}) for v in evidence)

def test_need_user_evidence_resumes_then_resolves():
    e=make(); s=e.start("evidence_s06_evidence_request","need-user")
    assert not e.send(s,"请处理这个问题").terminal and s.state=="NEED_USER_EVIDENCE"
    assert not e.send(s,"截图证据已提供").terminal and s.state=="RESUMING"
    assert e.send(s,"继续处理").terminal and s.state=="RESOLVED_IN_PLATFORM"
