# DeepSeek DEV Proxy

This is a Hackathon DEV Harness, not a production deployment.

Architecture:

`APK takeScreenshot/observation → local HTTP proxy → DeepSeek V4 Flash JSON planner → APK schema validation → Accessibility Executor → verify`

The APK contains no DeepSeek provider key. The proxy reads `DEEPSEEK_API_KEY` only from the Windows process environment and binds to `127.0.0.1:8765`. For the connected OPPO development device, use:

```powershell
$env:DEEPSEEK_API_KEY = "<your key>"
py -3 tools/deepseek_proxy.py
adb reverse tcp:8765 tcp:8765
```

The proxy exposes only `POST /v1/plan`. It enforces a 64 KiB request limit, observation element limit, 500 max output tokens, 30 second upstream timeout, one retry, two concurrent requests, per-minute and daily request limits, one action per case, and repeat-action rejection. It never logs the key, request body, screenshots, OCR text, or provider response.

The endpoint is a local-only development bridge. A submitted product build must replace it with the same server-side proxy deployed behind an authenticated company-controlled endpoint; it must not require USB, ADB, or a user's provider key.
