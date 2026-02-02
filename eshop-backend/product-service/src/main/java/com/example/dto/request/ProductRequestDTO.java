package com.example.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequestDTO {

    @NotBlank(message = "Product name is required")
    private String name;

    private String description;

    @NotBlank(message = "Brand is required")
    private String brand;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal price;

    private BigDecimal discountPrice;

    private Integer discountPercentage;

    @NotNull(message = "Category is required")
    private String categoryId;

    @Min(value = 0, message = "Stock quantity cannot be negative")
    private Integer stockQuantity;

    private List<String> imageUrls = new ArrayList<>();

    private String sku;

    private boolean active = true;

    private boolean featured = false;

    private Map<String, String> specifications = new HashMap<>();

    private List<String> tags = new ArrayList<>();

    private Integer weight;

    private ProductDimensionsDTO dimensions;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductDimensionsDTO {
        private Double length;
        private Double width;
        private Double height;
    }
}