package com.example.shop;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

/** Keeps one simple in-memory cart per chat session. */
@Service
public class CartService {

    public record CartLine(Long productId, String name, int quantity, double lineTotal) {}

    private final Map<String, Map<Long, Integer>> carts = new ConcurrentHashMap<>();
    private final ProductRepository products;

    public CartService(ProductRepository products) {
        this.products = products;
    }

    public String add(String sessionId, Long productId, int quantity) {
        if (quantity < 1 || quantity > 10) {
            return "Quantity must be between 1 and 10.";
        }
        Product p = products.findById(productId).orElse(null);
        if (p == null) {
            return "No product with id " + productId;
        }
        Map<Long, Integer> cart = carts.computeIfAbsent(sessionId, k -> new ConcurrentHashMap<>());
        int newQty = cart.getOrDefault(productId, 0) + quantity;
        if (newQty > p.getStock()) {
            return "Only " + p.getStock() + " of " + p.getName() + " in stock.";
        }
        cart.put(productId, newQty);
        return "Added " + quantity + " x " + p.getName() + " to the cart.";
    }

    public List<CartLine> view(String sessionId) {
        Map<Long, Integer> cart = carts.getOrDefault(sessionId, Map.of());
        List<CartLine> lines = new ArrayList<>();
        cart.forEach((id, qty) ->
            products.findById(id).ifPresent(p ->
                lines.add(new CartLine(id, p.getName(), qty, p.getPrice() * qty))));
        return lines;
    }

    public void clear(String sessionId) {
        carts.remove(sessionId);
    }
}
