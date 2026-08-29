import random,time
from .models import Session,TrajectoryEvent,SupportObservation,now_iso
from .signals import extract_signals
ALIASES={"RESOLVED":"RESOLVED_IN_PLATFORM","REAL_HUMAN":"HUMAN_AGENT","NEED_USER":"NEED_USER_EVIDENCE","DEAD_END":"PLATFORM_PATH_EXHAUSTED"}
BUSINESS_TERMINALS={"RESOLVED_IN_PLATFORM","ESCALATION_READY","USER_CANCELLED"}
class CaseEngine:
    def __init__(self,scenarios): self.scenarios=scenarios
    def start(self,scenario_id,session_id,seed=42,max_turns=None):
        s=self.scenarios[scenario_id]; return Session(session_id,scenario_id,seed,max_turns or s["max_turns"],s["initial_state"])
    def send(self,session,message):
        if session.terminal: return SupportObservation("Session is terminal.",session.state,len(session.events),True)
        started=time.perf_counter(); sc=self.scenarios[session.scenario_id]; current=ALIASES.get(session.state,session.state); session.state=current; signals=extract_signals(message)
        spec=sc["states"].get(current,{"rules":[]}); matched=None; target=current; reason="default state behavior"; rng=random.Random(session.seed+len(session.events))
        if current=="PLATFORM_PATH_EXHAUSTED": target,reason="BUILD_ESCALATION_PACKAGE","path exhausted; build escalation package"
        elif current=="BUILD_ESCALATION_PACKAGE": target,reason="ESCALATION_READY","escalation package complete"
        elif current=="NEED_USER_EVIDENCE" and "provide_new_evidence" in signals: target,reason="RESUMING","user supplied authorized evidence; resume Case"
        elif current=="RESUMING": target,reason="RESOLVED_IN_PLATFORM","Case resumed after required user action"
        for rule in ([] if target!=current else spec.get("rules",[])):
            if rule.get("signal") in signals or rule.get("signal")=="any":
                if rule.get("weight",1)<1 and rng.random()>rule["weight"]: continue
                matched=rule["id"]; target=rule["next_state"]; reason=rule.get("reason",rule["id"]); break
        if target==current: session.loop_count+=1
        else: session.state_transition_count+=1
        reply=sc["response_templates"].get(target,sc["response_templates"].get(current,"Acknowledged."))
        if session.events and session.events[-1].support_reply==reply: session.repeated_response_count+=1
        target=ALIASES.get(target,target); turn=len(session.events)+1; terminal=target in BUSINESS_TERMINALS or target in sc["terminal_states"]; max_hit=turn>=session.max_turns and not terminal and current not in {"PLATFORM_PATH_EXHAUSTED","BUILD_ESCALATION_PACKAGE"}
        limits=sc.get("loop_counters", {})
        same_state=1 + sum(1 for e in reversed(session.events) if e.next_state == current)
        same_reply=1 + sum(1 for e in reversed(session.events) if e.support_reply == reply)
        no_progress=session.loop_count + 1 if target == current else 0
        breaker = ("max_turns" if max_hit else None)
        if not breaker and same_state >= limits.get("max_same_state_count", 10**9): breaker="max_same_state_count"
        if not breaker and same_reply >= limits.get("max_identical_response_count", 10**9): breaker="max_identical_response_count"
        if not breaker and no_progress >= limits.get("max_no_progress_turns", 10**9): breaker="max_no_progress_turns"
        if breaker: target,terminal,session.max_turn_hit,session.breaker_reason,reason="PLATFORM_PATH_EXHAUSTED",False,True,breaker,breaker+" breaker; continue to escalation package"; reply=sc["response_templates"]["PLATFORM_PATH_EXHAUSTED"]
        event=TrajectoryEvent(session.session_id,session.scenario_id,turn,now_iso(),current,message,signals,matched,reason,target,reply,terminal,session.seed,sc.get("source_sample_ids",[]),round((time.perf_counter()-started)*1000,3))
        session.events.append(event); session.history.append(event.to_dict()); session.state=target; session.terminal=terminal
        return SupportObservation(reply,target,turn,terminal,{"signals":signals,"matched_rule":matched,"transition_reason":reason})
    def replay(self,scenario_id,actions,seed=42):
        s=self.start(scenario_id,"replay",seed)
        for a in actions:
            self.send(s,a)
            if s.terminal: break
        return [(e.next_state,e.matched_rule,e.support_reply) for e in s.events]
