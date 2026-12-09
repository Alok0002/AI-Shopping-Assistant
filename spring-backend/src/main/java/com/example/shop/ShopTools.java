package com.example.shop;

import java.util.List;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/** Functions the AI model is allowed to call. Everything it knows about the shop comes from here. */
@Component
public class ShopTools {

    private final ProductRepository products;
    private final CartService cart;

    public ShopTools(ProductRepository products, CartService cart) {
        this.products = products;
        this.cart = cart;
    }

    @Tool(description = "Search products by keyword (name, category or description) and a maximum price in rupees. Returns id, name, price and stock.")
    public List<Product> searchProducts(
            @ToolParam(description = "Keyword such as shoes, earbuds, jacket") String keyword,
            @ToolParam(description = "Maximum price in rupees. Use 1000000 if the customer gave no limit") double maxPrice) {
        return products.search(keyword, maxPrice);
    }

    @Tool(description = "Check how many units of a product are in stock")
    public String checkStock(@ToolParam(description = "Product id") Long productId) {
        return products.findById(productId)
                .map(p -> p.getName() + ": " + p.getStock() + " in stock")
                .orElse("No product with id " + productId);
    }

    @Tool(description = "Add a product to the customer's cart")
    public String addToCart(
            @ToolParam(description = "Product id") Long productId,
            @ToolParam(description = "Quantity, 1 to 10") int quantity,
            ToolContext context) {
        return cart.add(sessionId(context), productId, quantity);
    }

    @Tool(description = "Show what is currently in the customer's cart")
    public List<CartService.CartLine> viewCart(ToolContext context) {
        return cart.view(sessionId(context));
    }

    private String sessionId(ToolContext context) {
        return String.valueOf(context.getContext().get("sessionId"));
    }
}
