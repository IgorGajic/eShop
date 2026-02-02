package com.example.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartItemDTO {
    private String productId;
    private String productName;
    private String productImage;
    private BigDecimal price;
    private BigDecimal discountPrice;
    private Integer quantity;
    private BigDecimal subtotal;
}