package com.demo.buggyshop.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String description;

    private Double price;

    private Integer stockQuantity;

    @Enumerated(EnumType.STRING)
    private Category category;

    private Boolean active;

    public enum Category {
        ELECTRONICS,
        CLOTHING,
        FOOD,
        BOOKS,
        SPORTS
    }
}
