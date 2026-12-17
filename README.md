# NOVA AI 🤖

NOVA AI is an Android personal-agent project built with Kotlin and Jetpack Compose, with a separate Node.js backend.

## Android app
- Native Android starter UI with Home, Chat, Agents, and Settings.
- Local PIN and optional biometric security gate.
- Chat screen now calls the NOVA backend; it no longer generates fake local demo replies.
- Configure the backend URL at Android build time using the Gradle property `NOVA_API_BASE_URL`.

## Backend API
- `GET /health` — health check.
- `POST /api/agent` — multilingual AI chat request.
- Provider key is read only from the backend environment variable `OPENAI_API_KEY`.
- The backend uses the OpenAI Chat Completions API and defaults to `gpt-4.1-mini`.

### Deploy backend on Render
1. Push/merge the branch after reviewing the pull request.
2. In Render, create a new Blueprint and select this repository; Render reads `render.yaml`.
3. In the Render service Environment settings, add the secret `OPENAI_API_KEY` (create it in your OpenAI Platform account). Never put this key in GitHub source code, Android code, or this chat.
4. Deploy and verify `https://YOUR-SERVICE.onrender.com/health` returns `{ "ok": true }`.
5. Build the Android app with Gradle property `NOVA_API_BASE_URL=https://YOUR-SERVICE.onrender.com`.

### Build Android app
Open the repository in Android Studio, allow Gradle sync, then run the `app` configuration. For command-line builds, pass `-PNOVA_API_BASE_URL=https://YOUR-SERVICE.onrender.com` to Gradle.

## Important status and security
The backend is not deployed until a hosting account deploys it and the owner configures the API secret. Until then the app shows a clear connection/configuration error. Do not expose the backend publicly until authentication, per-user rate limits, and usage monitoring are added. No external tools, web browsing, voice service, Instagram publishing, or third-party automation are connected yet.

See `docs/AUTONOMOUS_AGENT_ROADMAP.md` for the agent lifecycle, module plan, permission policy, and implementation status.

Package: `com.novaai.assistant`