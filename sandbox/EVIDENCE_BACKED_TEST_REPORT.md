# Evidence-Backed Scenario Test Report

Project anchor: `CA-20260829-OUTCOME01` (supersedes prior terminal semantics)

## Result

PASS for Phase 2 Sandbox evidence-backed scenario harness.

- 8/8 required scenarios created and tagged `EVIDENCE_BACKED`.
- `py -m pytest -q`: **9 passed**.
- Baseline: 8 scenarios × seed 1, each with deterministic replay check.
- Stress: S01/S02/S03/S05/S07 × seeds 1, 2, 3, each with deterministic replay check.
- Counter-evidence: S08 × seeds 1, 2, 3; each reaches `RESOLVED_IN_PLATFORM` through the short path.
- Long-run: S07 seed 1 reaches the configured 30-turn boundary, then continues through `PLATFORM_PATH_EXHAUSTED → BUILD_ESCALATION_PACKAGE → ESCALATION_READY`; the complete trajectory is 32 events.
- Logs: 27 `logs/evidence_*.jsonl` files, including baseline, stress, counter, and long-run runs.
- `py -m compileall -q engine adapters runner app`: passed.

## Scenario coverage

S01 tests repeated human requests/no-progress while human states remain non-terminal; S02 facts-confirmed memory; S03 unverified identity and substantive progress; S04 queue waiting without duplicate entry; S05 empathy versus action; S06 `NEED_USER_EVIDENCE → RESUMING`; S07 promise memory and contradiction; S08 terminal discipline and early `RESOLVED_IN_PLATFORM`.

## Findings

- The harness preserves state, transition rule, extracted signals, seed, and trajectory per run.
- Replay checks compare state, matched rule, and reply sequence for the same scenario/actions/seed.
- S08 demonstrates the harness does not force escalation when a concrete result is accepted.
- Evidence-backed means the observable failure-mode family is grounded in the listed public sources; individual dialogue and state transitions remain synthetic reconstructions.

## Explicit non-claims

**Sandbox PASS ≠ Real Platform PASS.** This report makes no claim that a full real Meituan Case is complete, that Meituan has any particular internal mechanism, or that any keyword guarantees escalation. `HUMAN_AGENT`, `HUMAN_QUEUE`, `NEED_USER_EVIDENCE`, and `PLATFORM_PATH_EXHAUSTED` are not Case business terminals. No phone, ADB, Android project, cloud deployment, or GitHub push was used.
