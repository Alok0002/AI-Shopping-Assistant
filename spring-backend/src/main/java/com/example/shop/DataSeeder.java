package com.example.shop;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Loads a few sample products on startup. */
@Component
public class DataSeeder implements CommandLineRunner {

    private final ProductRepository repo;

    public DataSeeder(ProductRepository repo) {
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        repo.saveAll(List.of(
            new Product("Runner Lite Shoes", "shoes", 2499, 12, "Lightweight running shoes with breathable mesh"),
            new Product("Trail Grip Shoes", "shoes", 3999, 5, "Waterproof trail running shoes with strong grip"),
            new Product("Classic White Sneakers", "shoes", 1999, 20, "Everyday casual sneakers"),
            new Product("Wireless Earbuds Pro", "electronics", 2999, 30, "Bluetooth earbuds with 24 hour battery"),
            new Product("Budget Earphones", "electronics", 499, 100, "Wired earphones with mic"),
            new Product("Smart Watch Fit", "electronics", 3499, 0, "Fitness watch with heart rate monitor"),
            new Product("Cotton T-Shirt", "clothing", 599, 50, "100 percent cotton, regular fit"),
            new Product("Rain Jacket", "clothing", 1799, 8, "Waterproof packable rain jacket"),
            new Product("Steel Water Bottle", "accessories", 699, 40, "1 litre insulated steel bottle"),
            new Product("Laptop Backpack", "accessories", 1299, 15, "Water resistant backpack, fits 15 inch laptop"),
            new Product("Laptop Charger", "accessories", 899, 25, "100W fast charger for laptops")
        ));
    }
}
