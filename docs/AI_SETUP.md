# Optional AI — local development

FocusAI runs without AI, network access or a paid API. For a connected-AI demonstration use the debug app and the local Ollama proxy. Install Python 3 and [Ollama](https://ollama.com/) separately; download a suitable model after checking its license and hardware requirements.

## Run the proxy

From the project root on Windows:

```powershell
ollama pull qwen2.5:1.5b
ollama list
# If Ollama is not already running, start ollama serve in a separate terminal.
cd backend
python server.py
```

Expected proxy startup: `FocusAI proxy: http://127.0.0.1:8787/rank (loopback only)`.

In another terminal:

```powershell
Invoke-RestMethod http://127.0.0.1:11434/api/tags
Invoke-RestMethod http://127.0.0.1:8787/health
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb reverse tcp:8787 tcp:8787
& $adb reverse --list
```

The health response reports proxy configuration, not successful live inference. Keep both services running and connect only the intended device (use `adb -s SERIAL` if multiple are attached).

## Test an actual suggestion

```powershell
$body = @{
    schemaVersion = 1
    operation = "advice"
    kind = "BREAKDOWN"
    context = "Task: Implement Room Database. Estimated duration: 90 minutes."
} | ConvertTo-Json
Invoke-RestMethod -Uri "http://127.0.0.1:8787/rank" -Method Post -ContentType "application/json" -Body $body -TimeoutSec 100 | ConvertTo-Json -Depth 10
```

The response should contain schemaVersion 1 and one to five suggestion strings. Exact model text varies.

If configuring a token, set `FOCUSAI_PROXY_TOKEN` in the proxy terminal before starting the server, pass the corresponding Authorization bearer header in test calls, and enter the same value in the app. No token is needed for the default loopback-only demo. Never commit the token. Change model with `FOCUSAI_MODEL` in the same terminal before starting the proxy.

## App walkthrough

1. Run the debug variant, create a test task such as "Implement Room Database" and choose a duration.
2. Settings → AI connection → save `http://127.0.0.1:8787/rank`.
3. Open Intelligent planner → Use connected AI → grant consent.
4. Choose Task breakdown and the test task → Get suggestions. Wait for the model result.
5. A connected result is labelled "AI-generated suggestions". Review and choose Add checklist to task if desired. If unavailable, local suggestions are explicitly labelled.
6. Generate a daily or weekly plan if desired, then approve or discard the preview.

## Troubleshooting

| Situation | Action |
| --- | --- |
| Proxy unreachable | Confirm server.py is still running, check /health and reapply adb reverse after device reconnect. |
| Model unavailable / invalid response | Confirm the expected model is in ollama list; test the structured request from PowerShell. |
| AI unavailable / timeout | Check direct proxy response time; prefer the verified ADB reverse path over 10.0.2.2 if the emulator host route times out. Use a smaller compatible local model if necessary. |
| Connected result not generated | Verify the switch, consent, endpoint and optional token. Ensure an eligible task exists. |
| Signed release rejects HTTP | Expected: release requires a compatible HTTPS endpoint. Use the debug build for loopback testing. |

Do not expose the bundled development proxy publicly. It binds to 127.0.0.1; it is intentionally not a hosted production AI service. AI results can be inaccurate or irrelevant even when structurally valid; inspect changes before approval.
