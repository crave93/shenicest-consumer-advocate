# Case Outcome Ontology Lock — CA-20260829-OUTCOME01

This lock supersedes older terminal/Product Acceptance definitions while preserving Role Safety, real Meituan, delegation, and user-auth boundaries.

Business Case terminals are only:

- `RESOLVED_IN_PLATFORM`
- `ESCALATION_READY`
- `USER_CANCELLED` (system stop, not product success)

`AI_SUPPORT`, `HUMAN_QUEUE`, `HUMAN_AGENT`, `UNKNOWN_AGENT` are counterparty states. `RUNNING`, `WAITING_FOR_PLATFORM`, `NEED_USER_*`, and `RESUMING` are control states. `PROGRESSING`, `NEED_INFO`, `FAQ_LOOP`, `REPEATED_ANSWER`, `EMPATHY_NO_ACTION`, `POSSIBLE_FAKE_ESCALATION`, `RESOLUTION_OFFERED`, and `PLATFORM_PATH_EXHAUSTED` are progress/strategy states. None are Case terminals.

The Android state machine now rejects non-business terminal outcomes, records `PLATFORM_PATH_EXHAUSTED` before building an `ESCALATION_READY` package, and records no-new-reply as `WAITING_FOR_PLATFORM`. The 2-cycle reply test remains smoke evidence, not Product Acceptance.

Regression: `python tools/test_case_outcome_ontology.py`.
