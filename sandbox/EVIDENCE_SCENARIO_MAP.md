# Evidence Scenario Map

Scope: public, observable behavior reconstruction only. `EVIDENCE_BACKED` describes the failure-mode family, not a claim about hidden platform mechanisms. Exact dialogue, transitions, and seeds are synthetic test data. Under locked ontology `CA-20260829-OUTCOME01`, only `RESOLVED_IN_PLATFORM`, `ESCALATION_READY`, and `USER_CANCELLED` are business terminals.

| Scenario | Observed behavior | Evidence source | Source type | Reconstruction note | Confidence |
|---|---|---|---|---|---|
| S01 Repeated human request loop | Repeated requests for human, circular/standard replies, difficult escalation | R1, R2, R7 | institutional + survey + institutional | Modeled as ignored requests and observable no-progress; no keyword routing inferred | HIGH |
| S02 Repeated information request | Previously supplied facts are requested again after service switching | R4, R6 | official standard interpretation + media test | Modeled as context loss and facts-confirmed memory; no cause or intent inferred | HIGH |
| S03 AI/human identity ambiguity | Upgrade/specialist language may be followed by templated replies | R5, R7 | media test + institutional | State remains possible/unverified until substantive observable handling | MEDIUM |
| S04 Queue wall / long waiting | 99+ / long waiting can occur, while smooth human access is also possible | R5 | media test + counterexample | Waiting ticks represent platform wait, not agent latency or hidden queue policy | MEDIUM |
| S05 Empathy without action | Apology/understanding language can coexist with unanswered core question | R1, R6, R7 | institutional + media test + institutional | Modeled as no-action observable output; no intent judgment | HIGH |
| S06 Evidence request / Need User | Support may request photos/screenshots/evidence for a consumer case | current verified Case pattern / R1 | public VOC + institutional | Missing evidence pauses for user; authorized evidence can progress; no evidence is fabricated | LOW–MEDIUM |
| S07 Conflicting agents | Different service layers may provide incompatible observable answers | R4 | official standard interpretation | Records prior promise and requests unified handling; no policy truth is invented | MEDIUM |
| S08 Fast resolution (counter-evidence) | Many users value efficiency; smooth human access and quick handling are possible | R3, R5 | consumer survey + media test | Forces early `RESOLVED_IN_PLATFORM` and prevents adversarial-only bias | HIGH |

Source shorthand follows the Phase 2 Minimum Evidence Pack: R1 SAMR 2024 complaint analysis; R2 iiMedia 2026–2027; R3 iiMedia 2025–2026 positive efficiency findings; R4 GB/T 47746—2026 interpretation; R5 22-app media test; R6 Xinhua/Xinhuanet interviews/tests; R7 China Consumers Association 2026 H1 analysis.

Anti-drift audit: no row asserts internal routing, weights, prompts, intent, illegality, or guaranteed keyword outcomes. S08 is explicitly a counter-evidence scenario. Human/queue/Need User/path-exhausted states are non-terminal; path exhaustion must produce an escalation package before `ESCALATION_READY`.
