package com.demo.buggyshop.repository;

import com.demo.buggyshop.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategory(Product.Category category);

    List<Product> findByActiveTrue();

    List<Product> findByStockQuantityGreaterThan(int quantity);

    List<Product> findByPriceBetween(double min, double max);
}
