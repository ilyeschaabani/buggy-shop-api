package com.demo.buggyshop.service;

import com.demo.buggyshop.entity.Product;
import com.demo.buggyshop.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final ProductRepository productRepository;

    public Map<String, Object> getInventorySummary() {
        List<Product> allProducts = productRepository.findAll();

        int totalProducts = allProducts.size();
        int totalStock = allProducts.stream()
                .mapToInt(Product::getStockQuantity)
                .sum();

        // BUG 15: division by zero when no products exist
        double averageStock = totalStock / totalProducts;

        long outOfStockCount = allProducts.stream()
                .filter(p -> p.getStockQuantity() <= 0)
                .count();

        // BUG 16: calculates percentage wrong (divides count by 100 instead of multiplying)
        double outOfStockPercent = outOfStockCount / 100.0 * totalProducts;

        double totalInventoryValue = allProducts.stream()
                .mapToDouble(p -> p.getPrice() * p.getStockQuantity())
                .sum();

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalProducts", totalProducts);
        summary.put("totalStock", totalStock);
        summary.put("averageStock", averageStock);
        summary.put("outOfStockCount", outOfStockCount);
        summary.put("outOfStockPercent", outOfStockPercent);
        summary.put("totalInventoryValue", totalInventoryValue);

        return summary;
    }

    public boolean isProductAvailable(Long productId, int requestedQuantity) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) {
            return false;
        }
        // BUG 17: uses > instead of >= (if stock == requested, returns false)
        return product.getStockQuantity() > requestedQuantity;
    }

    public Map<Product.Category, Long> getStockByCategory() {
        List<Product> products = productRepository.findAll();
        Map<Product.Category, Long> stockByCategory = new HashMap<>();

        for (Product product : products) {
            Product.Category cat = product.getCategory();
            // BUG 18: overwrites instead of accumulating stock per category
            stockByCategory.put(cat, (long) product.getStockQuantity());
        }

        return stockByCategory;
    }

    public List<Product> getLowStockProducts(int threshold) {
        // BUG 19: returns products with stock ABOVE threshold instead of below
        return productRepository.findByStockQuantityGreaterThan(threshold);
    }
}
