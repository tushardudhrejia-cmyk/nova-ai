# NOVA AI — Autonomous Agent Roadmap

## Product direction
NOVA is intended to become a multilingual personal agent, not merely a chat screen. The Android app is the client; model calls and provider secrets belong on a trusted backend.

## Agent lifecycle
1. Receive a text or voice request.
2. Detect language and intent.
3. Produce a short plan for multi-step work.
4. Select only registered, allowlisted tools.
5. Classify each action as read-only or side-effecting.
6. Ask the user to approve side-effecting actions.
7. Execute through a connected integration and capture its result.
8. Report what succeeded, what failed, and what remains.

## Modules
- Personal AI chat and task planning
- Voice input and spoken responses
- Automatic language detection and multilingual replies
- Instagram content studio (ideas, hooks, captions, hashtags, calendar)
- Web research and summarization
- Automation workflows and scheduled tasks
- User-approved memory and preferences
- Agent activity log, cancellation, retry, and task status
- Security settings and session lock

## Permission policy
Approval is required before posting, sending messages, purchasing, deleting, changing account/security settings, sharing private data, or taking any other external action with meaningful consequences. Approval must be tied to the exact action and its parameters. A generic prior approval is not enough.

Read-only research can run without a separate approval when requested. Tool access must be explicitly connected and scoped. Never expose provider keys in the Android app, logs, repository, or client responses.

## Current implementation status
- Android Compose starter app: present.
- Local PIN/biometric gate: present on the development branch; device biometrics depend on enrolled biometrics.
- Backend HTTP service: added in this branch. It provides /health and /api/agent.
- Android chat now sends requests to the backend; the local hardcoded demo-reply function has been removed.
- Android backend URL is configurable through the Gradle property NOVA_API_BASE_URL.
- AI provider integration: endpoint requires a server-side OPENAI_API_KEY and backend deployment. Neither the hosting service nor the API secret has been configured by the user yet.
- Voice, web search tools, Instagram publishing, third-party integrations, durable memory, and real multi-step tool execution: not connected yet.
- The backend currently returns AI chat responses only. It does not execute external tools and must not be described as a fully autonomous production agent.
- A Render deployment blueprint is included, but the service should not be exposed publicly until authentication, rate limiting, and usage monitoring are added.

## Run the backend locally
Requires Node.js 20 or newer.
1. Copy backend/.env.example to backend/.env (do not commit the real .env).
2. Set OPENAI_API_KEY in your local environment.
3. Run npm start from the backend directory.
4. Check GET /health and send POST /api/agent with JSON: {"message":"नमस्ते NOVA","language":"auto"}.

For deployment, configure secrets in the hosting provider's secret manager, add authentication and per-user rate limits, and use HTTPS. Do not expose this endpoint publicly without authentication.