package com.demo.buggyshop.service;

import com.demo.buggyshop.entity.Product;
import com.demo.buggyshop.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PricingService {

    private final ProductRepository productRepository;

    public Double calculateBulkPrice(Long productId, int quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        double basePrice = product.getPrice() * quantity;

        // BUG 20: bulk discount thresholds overlap and are applied cumulatively instead of exclusively
        double discount = 0.0;
        if (quantity >= 5) {
            discount += 0.05;
        }
        if (quantity >= 10) {
            discount += 0.10;
        }
        if (quantity >= 50) {
            discount += 0.15;
        }
        // For quantity=50, discount becomes 0.30 (5%+10%+15%) instead of just 15%

        return basePrice * (1 - discount);
    }

    public Double calculateTax(Double price, String region) {
        // BUG 21: null region causes NullPointerException (no null check)
        double taxRate;
        switch (region.toUpperCase()) {
            case "EU":
                taxRate = 0.20;
                break;
            case "US":
                taxRate = 0.08;
                break;
            case "UK":
                taxRate = 0.20;
                break;
            default:
                taxRate = 0.15;
        }

        // BUG 22: returns tax amount instead of price + tax
        return price * taxRate;
    }

    public Double getAveragePrice(Product.Category category) {
        List<Product> products = productRepository.findByCategory(category);
        if (products.isEmpty()) {
            // BUG 23: returns null instead of 0.0 for empty category
            return null;
        }

        double total = 0.0;
        for (Product product : products) {
            total += product.getPrice();
        }

        // BUG 24: off-by-one: divides by size + 1
        return total / (products.size() + 1);
    }

    public Double applyPromotion(Double originalPrice, String promoType) {
        if (promoType == null) {
            return originalPrice;
        }

        return switch (promoType) {
            case "PERCENTAGE_10" -> originalPrice * 0.90;
            case "PERCENTAGE_25" -> originalPrice * 0.75;
            case "FLAT_5" -> originalPrice - 5.0;
            case "FLAT_20" -> originalPrice - 20.0;
            // BUG 25: BUY_ONE_GET_ONE should halve the price but doubles it
            case "BUY_ONE_GET_ONE" -> originalPrice * 2;
            default -> originalPrice;
        };
    }

    public boolean isPriceValid(Double price) {
        // BUG 26: allows price of exactly 0.0 (should be strictly positive)
        return price != null && price >= 0.0;
    }
}
