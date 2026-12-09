const express = require("express");
const path = require("path");

const app = express();
const PORT = process.env.PORT || 3000;
const SPRING_URL = process.env.SPRING_URL || "http://localhost:8080";

app.use(express.json());
app.use(express.static(path.join(__dirname, "public")));

// Very small rate limit: max 20 messages per minute per IP
const hits = new Map();
function rateLimit(req, res, next) {
  const now = Date.now();
  const recent = (hits.get(req.ip) || []).filter((t) => now - t < 60_000);
  if (recent.length >= 20) {
    return res.status(429).json({ reply: "Too many messages. Please wait a minute." });
  }
  recent.push(now);
  hits.set(req.ip, recent);
  next();
}

// The browser talks to Node; Node forwards to Spring Boot
app.post("/api/chat", rateLimit, async (req, res) => {
  const { sessionId, message } = req.body || {};
  if (typeof message !== "string" || !message.trim() || message.length > 500) {
    return res.status(400).json({ reply: "Please send a message (max 500 characters)." });
  }

  try {
    const response = await fetch(`${SPRING_URL}/chat`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ sessionId, message }),
    });
    if (!response.ok) throw new Error(`Spring returned ${response.status}`);
    res.json(await response.json());
  } catch (err) {
    console.error("Chat error:", err.message);
    res.status(502).json({ reply: "The assistant is unavailable right now. Is the Spring Boot app running?" });
  }
});

app.listen(PORT, () => {
  console.log(`Gateway running at http://localhost:${PORT}  ->  ${SPRING_URL}`);
});
