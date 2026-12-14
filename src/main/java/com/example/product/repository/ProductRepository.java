package com.example.product.repository;

import com.example.product.Product;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Bellek ici (in-memory) urun deposu. Veritabani yok, sadece bir Map.
 */
public class ProductRepository {

    // LinkedHashMap: ekleme sirasini korur, listeler hep ayni sirada gelir
    private final Map<Integer, Product> products = new LinkedHashMap<>();

    public ProductRepository() {
        add(1, "Laptop Pro 14", "14 inch laptop, 16GB RAM, 512GB SSD", 42999.90, true, "Electronics", 4.6f);
        add(2, "Wireless Mouse", "Ergonomic 2.4GHz wireless mouse", 549.90, true, "Electronics", 4.2f);
        add(3, "Noise Cancelling Headphones", "Over-ear Bluetooth headphones", 7999.00, false, "Electronics", 4.8f);
        add(4, "Clean Code", "Robert C. Martin - software craftsmanship book", 650.00, true, "Books", 4.7f);
        add(5, "Designing Data-Intensive Applications", "Martin Kleppmann - distributed systems book", 1200.00, false, "Books", 4.9f);
        add(6, "Coffee Maker", "Filter coffee machine, 1.2L", 2499.00, true, "Home", 4.1f);
        add(7, "Desk Lamp", "LED desk lamp with dimmer", 899.00, true, "Home", 3.9f);
        add(8, "Leather Wallet", "Genuine leather bifold wallet", 750.00, true, "Accessories", 4.3f);
        add(9, "Smart Watch Strap", "Silicone replacement strap", 299.00, false, "Accessories", 3.7f);
    }

    private void add(int id, String name, String description, double price,
                     boolean available, String category, float rating) {
        Product product = Product.newBuilder()
                .setProductId(id)
                .setName(name)
                .setDescription(description)
                .setPrice(price)
                .setAvailable(available)
                .setCategory(category)
                .setRating(rating)
                .build();
        products.put(id, product);
    }

    public Optional<Product> findById(int productId) {
        return Optional.ofNullable(products.get(productId));
    }

    public List<Product> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(products.values()));
    }

    public List<Product> findAvailable() {
        return products.values().stream()
                .filter(Product::getAvailable)
                .toList();
    }
}
