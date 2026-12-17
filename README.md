# NOVA AI 🤖

NOVA AI is an Android personal-agent project built with Kotlin and Jetpack Compose, with a separate Node.js backend scaffold.

## Android app
- Native Android starter UI with Home, Chat, Agents, and Settings sections.
- Local PIN and optional biometric security gate.
- Current chat UI still contains demo/local replies; connect it to the backend before treating it as live AI.

## Backend scaffold
- Node.js 20+ HTTP service in `backend/`.
- `GET /health` health check.
- `POST /api/agent` sends a multilingual chat request to the configured OpenAI-compatible Chat Completions endpoint.
- API credentials are read from server environment variables and must never be embedded in the Android app or committed to Git.

Run from `backend/`: set `OPENAI_API_KEY` in your environment, then run `npm start`. The backend listens on port 8787 by default.

Example request:
```json
{"message":"नमस्ते NOVA","language":"auto"}
```

## Important status
The backend currently supports AI chat only. It does not yet execute tools, browse the web, speak, publish to Instagram, or automate third-party accounts. Those integrations require implementation, deployment, authentication, and explicit user permissions.

See `docs/AUTONOMOUS_AGENT_ROADMAP.md` for the full agent lifecycle, module plan, safety rules, and implementation status.

## Build Android app
1. Open the repository in Android Studio.
2. Allow Gradle to sync.
3. Select the `app` run configuration.
4. Run on an Android device or emulator (Android 7.0 / API 24 or newer).

Package: `com.novaai.assistant`