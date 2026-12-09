AI Shopping Assistant (Spring AI + Node.js)

A chat-based shopping assistant for a small online store. Customers type in plain language, for example "Show me running shoes under 3000", and the AI agent searches the product database, checks stock and manages a cart.

It is a simple AI agent: the language model does not only produce text, it can also call Java methods (tools) that read and change shop data.

Features
Natural language product search with a price limit
Stock check for any product
Add to cart and view cart
Conversation memory per browser session ("add the cheapest one" works)
Product cards with images in the chat (optional, see "Product images")
Input validation and rate limiting in the Node.js gateway
Swap the AI provider (Ollama, OpenAI, Claude, Gemini) by changing configuration only
Architecture
Browser (chat page)
   |
   v
Node.js + Express (port 3000)
   - serves the chat page
   - validates messages, limits 20 messages per minute per user
   |
   v
Spring Boot + Spring AI (port 8080)  <- the agent
   - system prompt (rules for the assistant)
   - chat memory (per session)
   - tools: searchProducts, checkStock, addToCart, viewCart
   |            |
   v            v
 LLM        H2 in-memory database (sample products)
(Ollama / OpenAI / Claude / Gemini)
How one message flows
The user types a message in the browser.
Node checks the message and forwards it to Spring Boot.
Spring AI sends the message, the chat history and the list of tools to the LLM.
The LLM asks to run a tool, for example searchProducts("shoes", 3000).
Spring runs the Java method and returns real database results to the LLM.
The LLM writes the final answer from that data, and it goes back to the browser.
Tech stack
Part	Technology
Backend	Java 21, Spring Boot 3.4, Spring AI 1.0, Spring Data JPA
Database	H2 (in memory, resets on restart)
Gateway and UI	Node.js 20+, Express, HTML, CSS, JavaScript
AI model	Ollama (local, free) by default; OpenAI, Claude or Gemini optional
Build	Maven
Project structure
simple-ai-shop/
├── README.md
├── spring-backend/
│   ├── pom.xml
│   └── src/main/
│       ├── resources/application.yml
│       └── java/com/example/shop/
│           ├── ShopApplication.java    entry point
│           ├── ChatController.java     /chat endpoint, system prompt, memory
│           ├── ShopTools.java          tools the AI can call
│           ├── CartService.java        in-memory cart per session
│           ├── Product.java            product entity
│           ├── ProductRepository.java  database queries
│           └── DataSeeder.java         sample products loaded at startup
└── node-gateway/
    ├── package.json
    ├── server.js                       Express gateway
    └── public/
        ├── index.html                  chat page
        └── images/                     product images (optional)
Prerequisites
JDK 21 (check with java -version)
Maven 3.9+ (check with mvn -v)
Node.js 20+ (check with node -v)
One AI provider: Ollama (free, runs locally) or an API key for OpenAI, Claude or Gemini
Setup
1. Choose an AI provider
Option A: Ollama (free, no key)

Install Ollama from https://ollama.com/download, then download a model that supports tool calling:

ollama pull llama3.1

In spring-backend/pom.xml use this dependency:

xml
<artifactId>spring-ai-starter-model-ollama</artifactId>

In spring-backend/src/main/resources/application.yml:

yaml
spring:
  ai:
    ollama:
      base-url: http://localhost:11434
      chat:
        options:
          model: llama3.1
          temperature: 0.2

Local models are slower than cloud models, especially without a graphics card. llama3.2 is smaller and faster but less reliable at using tools.

Option B: OpenAI

Create an API key at https://platform.openai.com/api-keys (a ChatGPT subscription does not include API access, and billing credit is required).

pom.xml:

xml
<artifactId>spring-ai-starter-model-openai</artifactId>

application.yml:

yaml
spring:
  ai:
    openai:
      api-key: ${OPENAI_API_KEY}
      chat:
        options:
          model: gpt-4o-mini
          temperature: 0.2
Option C: Claude (Anthropic)

Create a key at https://console.claude.com (API billing is separate from a Claude chat subscription).

pom.xml:

xml
<artifactId>spring-ai-starter-model-anthropic</artifactId>

application.yml:

yaml
spring:
  ai:
    anthropic:
      api-key: ${ANTHROPIC_API_KEY}
      chat:
        options:
          model: claude-haiku-5-5
          temperature: 0.2
          max-tokens: 1024
Option D: Gemini (OpenAI-compatible endpoint)

Create a key at https://aistudio.google.com/apikey. Keep the OpenAI starter in pom.xml and use:

yaml
spring:
  ai:
    openai:
      api-key: ${GEMINI_API_KEY}
      base-url: https://generativelanguage.googleapis.com/v1beta/openai
      chat:
        completions-path: /chat/completions
        options:
          model: gemini-2.5-flash
          temperature: 0.2

Check current model names in each provider's documentation, because names change over time.

The rest of application.yml (server port, H2 database, JPA settings) stays the same for every option:

yaml
server:
  port: 8080

spring:
  application:
    name: shop
  datasource:
    url: jdbc:h2:mem:shopdb
    driver-class-name: org.h2.Driver
    username: sa
    password:
  jpa:
    hibernate:
      ddl-auto: create-drop
    open-in-view: false
2. Start the backend (window 1)

Windows PowerShell, one command at a time:

cd spring-backend
$env:OPENAI_API_KEY="your-key"      # only for OpenAI; use the matching variable for Claude or Gemini; not needed for Ollama
mvn spring-boot:run

Wait for Started ShopApplication. Keep this window open.

macOS or Linux:

cd spring-backend
export OPENAI_API_KEY=your-key
mvn spring-boot:run
3. Start the gateway (window 2)
cd node-gateway
npm install      # first time only
npm start

You should see Gateway running at http://localhost:3000.

4. Open the app

Go to http://localhost:3000.

Do not open port 8080 in the browser. That is the backend and it has no web page, so you will see a "Whitelabel Error Page".

Try these messages
Show me running shoes under 3000
Is the smart watch in stock?
Add the cheapest running shoes to my cart
What is in my cart?
API

The backend can also be called directly:

POST http://localhost:8080/chat
Content-Type: application/json

{"sessionId": "test1", "message": "Show me earbuds under 3000"}

PowerShell:

Invoke-RestMethod -Uri http://localhost:8080/chat -Method Post -ContentType "application/json" -Body '{"sessionId":"t1","message":"Show me earbuds under 3000"}'

The gateway exposes the same call at POST http://localhost:3000/api/chat.

Managing products

Edit the sample data. Open DataSeeder.java. Each product is one line:

java
new Product("Name", "category", price, stock, "description", "/images/file.jpg"),

Add or delete lines, then restart the backend.

Add and remove while running (optional). Add a ProductController with GET /products, POST /products and DELETE /products/{id}, then call it:

Invoke-RestMethod http://localhost:8080/products
Invoke-RestMethod -Uri http://localhost:8080/products/3 -Method Delete

This has no login, so use it only on your own computer.

Keep data after restart. Change the datasource URL to jdbc:h2:file:./data/shopdb, set ddl-auto: update, and make the seeder skip when repo.count() > 0.

Product images (optional)
Put image files in node-gateway/public/images/ (square, about 400x400).
Add an imageUrl field to Product and set it, for example /images/runner-lite.jpg.
Return the products found by searchProducts together with the reply from /chat.
Render them as cards in index.html.

Use your own photos or images with a licence that allows reuse.

Security notes
Never put API keys in code or commit them to Git. Use environment variables.
Do not share a key in chat or screenshots. If a key leaks, delete it and create a new one.
The AI can only use the tools listed in ShopTools.java. It cannot run SQL or change the catalogue.
The cart tool limits quantity to 1 to 10 and checks stock.
The product management API has no authentication, so it is for local use only.
Troubleshooting
Problem	Cause and fix
mvn or ollama is not recognized	The program is not on the Path for this window. Open a new PowerShell, or add the folder with $env:Path += ";C:\path\to\bin".
Whitelabel Error Page, status 404	You opened port 8080. Open http://localhost:3000.
"The assistant is unavailable"	The backend is stopped, or it returned an error. Check the backend window for ERROR or HTTP lines.
HTTP 400 or 401, invalid API key	The key is wrong, or it was not set in the same window before starting the backend. Restart the backend after setting it.
HTTP 404, model not found	Wrong model name or missing completions-path (Gemini). Fix application.yml and restart.
HTTP 429 or quota exceeded	Rate limit or no billing credit. Wait, or add credit.
Could not resolve placeholder	application.yml references a key variable that is not set.
Very slow replies	Local model on CPU. Use a smaller model (llama3.2) or a cloud provider.
Two commands run together	Run each PowerShell command on its own line and press Enter between them.
Limitations
Products and carts are in memory and reset when the backend restarts (unless you switch to a file or PostgreSQL database).
No user login, orders or payments.
Replies are not streamed, so the full answer appears at once.
Small local models can be inconsistent at calling tools.
Ideas for improvement
Replace H2 with PostgreSQL.
Add an Order table and a placeOrder tool that asks the customer to confirm first.
Add RAG (vector search with pgvector) for FAQs and the return policy.
Add login with JWT in the gateway and use the user id as the session id.
Stream replies word by word with Server-Sent Events.
Add Docker Compose to run everything with one command.
Add tests with JUnit and Testcontainers. the shop through the tools in `ShopTools.java`. It cannot run SQL.
- Carts are in memory, so they reset when Spring restarts.
