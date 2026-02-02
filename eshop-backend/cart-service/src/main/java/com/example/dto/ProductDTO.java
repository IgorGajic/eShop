package com.example.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class ProductDTO {
    private String id;
    private String name;
    private BigDecimal price;
    private BigDecimal discountPrice;
    private List<String> imageUrls = new ArrayList<>();
}