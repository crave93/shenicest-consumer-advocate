from engine.models import SupportObservation

class SandboxAdapter:
    """Future-compatible adapter; synthetic support behavior only."""
    def __init__(self, engine): self.engine = engine; self.session = None
    def start_case(self, scenario_id="template", seed=42, max_turns=None, session_id="case"):
        self.session = self.engine.start(scenario_id, session_id, seed, max_turns); return self.observe()
    def send(self, message): return self.engine.send(self.session, message)
    def observe(self):
        if not self.session: raise RuntimeError("case not started")
        return SupportObservation("", self.session.state, len(self.session.events), self.session.terminal)
    def get_state(self): return self.session.state
    def stop(self): self.session = None
