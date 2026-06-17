package com.demo.buggyshop.dto;

import com.demo.buggyshop.entity.Product;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponse {
    private Long id;
    private String name;
    private String description;
    private Double price;
    private Integer stockQuantity;
    private Product.Category category;
    private Boolean active;
    private Boolean inStock;
}
