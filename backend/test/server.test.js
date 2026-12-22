import test from "node:test";
import assert from "node:assert/strict";
import { spawn } from "node:child_process";
import { createServer } from "node:net";
import { once } from "node:events";
import { dirname, resolve } from "node:path";
import { fileURLToPath } from "node:url";

const backendDir = resolve(dirname(fileURLToPath(import.meta.url)), "..");
async function freePort() {
  const probe = createServer();
  probe.listen(0, "127.0.0.1");
  await once(probe, "listening");
  const { port } = probe.address();
  await new Promise((resolveClose, reject) => probe.close(error => error ? reject(error) : resolveClose()));
  return port;
}

test("NOVA backend HTTP contract", async t => {
  const port = await freePort();
  const child = spawn(process.execPath, ["src/server.js"], {
    cwd: backendDir,
    env: { ...process.env, PORT: String(port), OPENAI_API_KEY: "", NOVA_RATE_LIMIT_MAX: "5", NOVA_RATE_LIMIT_WINDOW_MS: "60000" },
    stdio: ["ignore", "pipe", "pipe"]
  });
  let output = "";
  child.stdout.on("data", chunk => { output += chunk.toString(); });
  child.stderr.on("data", chunk => { output += chunk.toString(); });

  const base = `http://127.0.0.1:${port}`;
  let ready = false;
  for (let attempt = 0; attempt < 50; attempt++) {
    if (child.exitCode !== null) break;
    try {
      const response = await fetch(`${base}/health`);
      if (response.ok) { ready = true; break; }
    } catch {}
    await new Promise(resolveWait => setTimeout(resolveWait, 100));
  }

  try {
    assert.equal(ready, true, `backend did not start. Output: ${output}`);

    await t.test("health check responds even with query parameters", async () => {
      const response = await fetch(`${base}/health?source=ci`);
      assert.equal(response.status, 200);
      const body = await response.json();
      assert.equal(body.ok, true);
      assert.equal(body.service, "nova-agent-backend");
    });

    await t.test("rejects malformed JSON", async () => {
      const response = await fetch(`${base}/api/agent`, {
        method: "POST", headers: { "content-type": "application/json" }, body: "{"
      });
      assert.equal(response.status, 400);
    });

    await t.test("rejects an empty message", async () => {
      const response = await fetch(`${base}/api/agent`, {
        method: "POST", headers: { "content-type": "application/json" },
        body: JSON.stringify({ message: "   " })
      });
      assert.equal(response.status, 400);
    });

    await t.test("reports missing provider configuration clearly", async () => {
      const response = await fetch(`${base}/api/agent`, {
        method: "POST", headers: { "content-type": "application/json" },
        body: JSON.stringify({ message: "नमस्ते" })
      });
      assert.equal(response.status, 503);
      assert.match((await response.json()).error, /OPENAI_API_KEY/);
    });

    await t.test("rejects oversized request bodies", async () => {
      const response = await fetch(`${base}/api/agent`, {
        method: "POST", headers: { "content-type": "application/json" },
        body: JSON.stringify({ message: "x".repeat(40_000) })
      });
      assert.equal(response.status, 413);
    });

    await t.test("requires JSON content type", async () => {
      const response = await fetch(`${base}/api/agent`, {
        method: "POST", headers: { "content-type": "text/plain" }, body: "hello"
      });
      assert.equal(response.status, 415);
    });

    await t.test("throttles requests after the configured limit", async () => {
      const response = await fetch(`${base}/api/agent`, {
        method: "POST", headers: { "content-type": "application/json" },
        body: JSON.stringify({ message: "rate limit check" })
      });
      assert.equal(response.status, 429);
      assert.ok(Number(response.headers.get("retry-after")) >= 1);
    });

    await t.test("returns 404 for unknown routes", async () => {
      const response = await fetch(`${base}/missing`);
      assert.equal(response.status, 404);
    });
  } finally {
    child.kill("SIGTERM");
    if (child.exitCode === null) {
      await Promise.race([once(child, "exit"), new Promise(resolveWait => setTimeout(resolveWait, 1500))]);
    }
  }
});
