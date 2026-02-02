package com.example.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {

    private String productId;
    private String productName;
    private String productImage;
    private String sku;
    private BigDecimal price;
    private BigDecimal discountPrice;
    private Integer quantity;
    private BigDecimal subtotal;

    // Helper method to calculate subtotal
    public void calculateSubtotal() {
        BigDecimal effectivePrice = (discountPrice != null && discountPrice.compareTo(BigDecimal.ZERO) > 0)
                ? discountPrice
                : price;
        this.subtotal = effectivePrice.multiply(BigDecimal.valueOf(quantity));
    }
}