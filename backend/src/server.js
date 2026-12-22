import { createServer } from "node:http";
import { randomUUID } from "node:crypto";

const PORT = Number(process.env.PORT || 8787);
const API_KEY = process.env.OPENAI_API_KEY;
const MODEL = process.env.OPENAI_MODEL || "gpt-4.1-mini";
const MAX_BODY_BYTES = 32 * 1024;
const RATE_LIMIT_WINDOW_MS = Number(process.env.NOVA_RATE_LIMIT_WINDOW_MS || 60_000);
const RATE_LIMIT_MAX = Number(process.env.NOVA_RATE_LIMIT_MAX || 30);
let rateWindowStartedAt = Date.now();
let rateWindowRequests = 0;

function isRateLimited() {
  const now = Date.now();
  if (now - rateWindowStartedAt >= RATE_LIMIT_WINDOW_MS) {
    rateWindowStartedAt = now;
    rateWindowRequests = 0;
  }
  rateWindowRequests += 1;
  return rateWindowRequests > RATE_LIMIT_MAX;
}

function send(res, status, body) {
  res.writeHead(status, { "content-type": "application/json; charset=utf-8", "cache-control": "no-store", "x-content-type-options": "nosniff" });
  res.end(JSON.stringify(body));
}

async function readJson(req) {
  let raw = "";
  for await (const chunk of req) {
    raw += chunk;
    if (Buffer.byteLength(raw) > MAX_BODY_BYTES) { const e = new Error("Request body too large"); e.status = 413; throw e; }
  }
  try { return JSON.parse(raw || "{}"); } catch { const e = new Error("Invalid JSON"); e.status = 400; throw e; }
}

const server = createServer(async (req, res) => {
  const requestId = randomUUID();
  const pathname = (req.url || "/").split("?")[0];
  if (req.method === "GET" && pathname === "/health") return send(res, 200, { ok: true, service: "nova-agent-backend", requestId });
  if (req.method !== "POST" || pathname !== "/api/agent") return send(res, 404, { error: "Not found", requestId });
  if (isRateLimited()) {
    res.setHeader("retry-after", String(Math.max(1, Math.ceil((RATE_LIMIT_WINDOW_MS - (Date.now() - rateWindowStartedAt)) / 1000))));
    return send(res, 429, { error: "NOVA is temporarily busy. Please try again shortly.", requestId });
  }
  if (!String(req.headers["content-type"] || "").toLowerCase().includes("application/json")) {
    return send(res, 415, { error: "Content-Type must be application/json", requestId });
  }
  try {
    const body = await readJson(req);
    const message = typeof body.message === "string" ? body.message.trim() : "";
    const language = typeof body.language === "string" ? body.language.slice(0, 32) : "auto";
    if (!message || message.length > 8000) return send(res, 400, { error: "message is required (max 8000 characters)", requestId });
    if (!API_KEY) return send(res, 503, { error: "AI provider is not configured. Set OPENAI_API_KEY on the server.", requestId });
    const upstream = await fetch("https://api.openai.com/v1/chat/completions", {
      method: "POST",
      headers: { authorization: "Bearer " + API_KEY, "content-type": "application/json" },
      body: JSON.stringify({
        model: MODEL, temperature: 0.4,
        messages: [
          { role: "system", content: "You are NOVA, a helpful multilingual personal AI agent. Understand Hindi, English, and other languages; reply in the user language. For complex requests, explain a short plan. Do not claim to have operated external apps, posted, sent messages, purchased, changed settings, or deleted data. Never claim a tool action was completed unless a connected tool confirms it. Explain when an external integration and explicit approval are needed." },
          { role: "user", content: "Preferred language: " + language + ". User request: " + message }
        ]
      }),
      signal: AbortSignal.timeout(30000)
    });
    const data = await upstream.json().catch(() => ({}));
    if (!upstream.ok) return send(res, 502, { error: "AI provider request failed", providerStatus: upstream.status, requestId });
    const answer = data.choices && data.choices[0] && data.choices[0].message && data.choices[0].message.content;
    if (typeof answer !== "string" || !answer.trim()) return send(res, 502, { error: "AI provider returned an empty response", requestId });
    return send(res, 200, { answer: answer.trim(), requestId, mode: "ai-chat", toolsExecuted: [] });
  } catch (error) {
    const status = error.status || (error.name === "TimeoutError" ? 504 : 500);
    if (status >= 500) console.error("NOVA request failed", { requestId, error: error.message });
    const message = status === 504 ? "AI request timed out" : status >= 500 ? "Internal server error" : error.message;
    return send(res, status, { error: message, requestId });
  }
});
server.listen(PORT, () => console.log("NOVA backend listening on port " + server.address().port));
