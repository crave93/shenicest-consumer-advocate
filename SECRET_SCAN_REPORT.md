# Release Staging Secret / Privacy Audit

Scope: `release_staging/shenicest-github-20260829` only. This audit was run after copying the release allowlist and before GitHub packaging.

## Checks

- Recursive filename review for private photos, screenshots, raw XML, media, proxy logs, payloads, build output, caches, and Python bytecode.
- Recursive content scan for provider-key formats (`sk-*`), bearer tokens, private-key blocks, hard-coded API-key assignments, and common personal-data fields.
- JSON parse check for all public evidence JSON.
- Root `.gitignore` review for secrets, local machine state, generated artifacts, raw evidence, and unreviewed payload/log files.

## Result

`PASS — no provider key, bearer token, private key, private food photo, raw page XML, raw screenshot, unreviewed proxy payload, or proxy runtime log is included in the release allowlist.`

The strings `DEEPSEEK_API_KEY` and `订单号` occur only as environment-variable/documentation or synthetic scenario vocabulary; they are not credentials or user values. `docs/DEEPSEEK_PROXY_DEV.md` contains a `<your key>` placeholder only.

Final README review completed: Chinese-first wording, `#shenicest-fission`, one real Meituan Case versus incomplete Consumer App golden path, Sandbox-only scope, DEV-harness boundary, and Verified/Unverified limits are explicit.

Sandbox Python caches copied from the source workspace are covered by the root ignore rule `__pycache__/` and `*.py[cod]`; they are not release content and must not be committed. The public `evidence/` directory contains reviewed summaries only.

## Excluded by design

- `debug/real_food_photo.jpg`
- All raw/unreviewed screenshots and page XML
- `proxy_diagnostics.jsonl`, `failing_reply_payload_sanitized.json`, and other unreviewed proxy artifacts
- `local.properties`, build directories, `.gradle/`, `.kotlin/`, `.pytest_cache/`, and Python bytecode
