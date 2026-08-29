# SheNicest Support Sandbox

PC-only **Adversarial / Stress Test Harness** for Consumer Advocate case logic. This is synthetic development tooling, not a Meituan replacement and not Real Platform Acceptance evidence. It uses state-machine rules, YAML scenarios, a rule-based signal extractor, templates, JSONL trajectories, and deterministic replay; no phone, ADB, LLM, API key, database, or cloud service is required.

## Run from zero (Windows PowerShell)

```powershell
py -m venv .venv
.\\.venv\\Scripts\\Activate.ps1
py -m pip install -e .
py -m pytest
py -m runner.autoplay --scenario dev_smoke_long --max-turns 50 --seed 42 --log logs\\dev_smoke_long.jsonl
uvicorn app.main:app --reload
```

Open `http://127.0.0.1:8000/`. API: `/health`, `/scenarios`, sessions, messages, autoplay, reset, and trajectory. `SandboxAdapter` exposes `start_case`, `send`, `observe`, `get_state`, and `stop` for future planner integration without touching `RealMeituanAdapter`.

All scenarios are `synthetic_dev_only`; research-backed fields are intentionally empty. Merge this directory into the canonical SheNicest repository at `/sandbox` or `/tools/support-sandbox`; do not create a second public repository.
