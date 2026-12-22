# NOVA AI backend deployment checklist

This project is not production-ready until the backend has an authenticated client flow and abuse controls.

## Before deployment
- [ ] Keep real credentials only in the hosting provider's secret manager.
- [ ] Never commit `.env`, API keys, access tokens, or Android signing keys.
- [ ] Use the included `backend/.env.example` only as a template.
- [ ] Add authentication for each app user and server-side authorization.
- [ ] Replace the in-memory emergency request throttle with shared per-user rate limits, request quotas, and usage monitoring. The current throttle is process-local and global, not a production per-user quota.
- [ ] Configure HTTPS and restrict allowed request origins where applicable.

## Render setup
1. Create a Blueprint from this repository; Render reads `render.yaml`.
2. Add `OPENAI_API_KEY` as a secret environment variable in the Render service.
3. Keep `OPENAI_MODEL` set to the intended model.
4. Deploy and check the service's `/health` endpoint.
5. Copy the real HTTPS service URL.

## Android setup
1. Build with `-PNOVA_API_BASE_URL=https://YOUR-SERVICE.onrender.com`.
2. Do not put the provider API key in Android resources, BuildConfig, or the APK.
3. Verify chat requests reach the backend and handle configuration errors.

## Current limitations
The backend currently performs AI chat only. It has a small process-local global throttle as an emergency guard; this resets on restart and is not a substitute for per-user limits. Voice input/output, web research tools, Instagram publishing, third-party integrations, persistent memory, and autonomous tool execution are not connected. Do not describe these as working until implemented and tested.

A static secret embedded in an Android APK is extractable and must not be treated as secure client authentication. Use a real user authentication flow before public deployment.
