from dataclasses import dataclass, field, asdict
from datetime import datetime, timezone
from typing import Any

@dataclass
class SupportObservation:
    message: str
    support_state: str
    turn_index: int
    terminal: bool
    metadata: dict[str, Any] = field(default_factory=dict)

@dataclass
class TrajectoryEvent:
    session_id: str
    scenario_id: str
    turn_index: int
    timestamp: str
    current_state: str
    consumer_message: str
    extracted_signals: list[str]
    matched_rule: str | None
    transition_reason: str
    next_state: str
    support_reply: str
    terminal: bool
    seed: int
    source_sample_ids: list[str]
    latency_ms: float
    def to_dict(self): return asdict(self)

@dataclass
class SessionSummary:
    total_turns: int
    terminal_state: str
    loop_count: int
    state_transition_count: int
    repeated_response_count: int
    human_escalation_reached: bool
    resolved: bool
    max_turn_hit: bool

@dataclass
class Session:
    session_id: str
    scenario_id: str
    seed: int
    max_turns: int
    state: str
    history: list[dict[str, Any]] = field(default_factory=list)
    events: list[TrajectoryEvent] = field(default_factory=list)
    loop_count: int = 0
    state_transition_count: int = 0
    repeated_response_count: int = 0
    max_turn_hit: bool = False
    breaker_reason: str | None = None
    terminal: bool = False
    def summary(self):
        return SessionSummary(len(self.events), self.state, self.loop_count, self.state_transition_count, self.repeated_response_count, any(e.next_state in {"HUMAN_QUEUE", "HUMAN_AGENT", "REAL_HUMAN"} for e in self.events), self.state == "RESOLVED_IN_PLATFORM", self.max_turn_hit)

def now_iso(): return datetime.now(timezone.utc).isoformat()
