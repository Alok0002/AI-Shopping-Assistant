package com.example.shop;

import java.util.Map;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {

    public record ChatRequest(String sessionId, String message) {}
    public record ChatResponse(String reply) {}

    private static final String SYSTEM_PROMPT = """
            You are a friendly shopping assistant for a small online store. Prices are in rupees.
            Always use the tools to get product data, stock and cart contents. Never invent products or prices.
            When you list products, include the id, name, price and whether it is in stock.
            Only add items to the cart when the customer clearly asks for it.
            If something is out of stock, say so and suggest a similar in-stock item.
            Keep answers short.
            """;

    private final ChatClient chatClient;

    public ChatController(ChatClient.Builder builder, ShopTools tools) {
        ChatMemory memory = MessageWindowChatMemory.builder().maxMessages(20).build();
        this.chatClient = builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultTools(tools)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(memory).build())
                .build();
    }

    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        String sessionId = (request.sessionId() == null || request.sessionId().isBlank())
                ? "default" : request.sessionId();

        String reply = chatClient.prompt()
                .user(request.message())
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, sessionId))
                .toolContext(Map.of("sessionId", sessionId))
                .call()
                .content();

        return new ChatResponse(reply);
    }
}
