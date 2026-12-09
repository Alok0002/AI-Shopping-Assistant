# Simple AI Shop Assistant (Spring AI + Node.js)

A small chat-based shopping assistant.

```
Browser  ->  Node.js (Express, port 3000)  ->  Spring Boot + Spring AI (port 8080)  ->  LLM
                                                      |
                                                H2 in-memory database (10 sample products)
```

- **Spring Boot + Spring AI**: the agent. The model can call 4 tools: `searchProducts`, `checkStock`, `addToCart`, `viewCart`. Chat memory remembers the conversation, so "add the cheapest one" works.
- **Node.js**: serves the chat page, validates input, rate limits, and forwards messages to Spring.
- **H2**: in-memory database with sample products, so nothing to install. Data resets on every restart.

## Requirements

- JDK 21
- Maven 3.9+
- Node.js 20+
- An OpenAI API key

## Run

Terminal 1 (backend):

```bash
cd spring-backend
export OPENAI_API_KEY=your-key-here      # Windows PowerShell: $env:OPENAI_API_KEY="your-key-here"
mvn spring-boot:run
```

Terminal 2 (gateway):

```bash
cd node-gateway
npm install
npm start
```

Open http://localhost:3000 and try:

- "Show me running shoes under 3000"
- "Is the smart watch in stock?"
- "Add the cheapest running shoes to my cart"
- "What is in my cart?"

You can test Spring alone without Node:

```bash
curl -X POST http://localhost:8080/chat -H "Content-Type: application/json" \
  -d '{"sessionId":"t1","message":"Show me earbuds under 3000"}'
```

## Using Claude instead of OpenAI

In `pom.xml`, replace `spring-ai-starter-model-openai` with `spring-ai-starter-model-anthropic`, and in `application.yml` replace the `openai` block with:

```yaml
spring:
  ai:
    anthropic:
      api-key: ${ANTHROPIC_API_KEY}
      chat:
        options:
          model: claude-sonnet-4-5
```

No Java code changes are needed.

## Where to go next

1. Replace H2 with PostgreSQL (change the driver and `datasource` URL).
2. Add an `Order` table and a `placeOrder` tool that requires the customer to confirm first.
3. Add RAG (pgvector) for FAQs and return policy.
4. Add login (JWT) in the Node gateway and use the user id as the session id.
5. Stream replies to the browser with Server-Sent Events.

## Notes

- Never put the API key in code or commit it to Git.
- The model can only touch the shop through the tools in `ShopTools.java`. It cannot run SQL.
- Carts are in memory, so they reset when Spring restarts.
