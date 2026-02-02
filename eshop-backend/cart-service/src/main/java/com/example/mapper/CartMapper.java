package com.example.mapper;

import com.example.dto.request.CartItemRequestDTO;
import com.example.dto.response.CartResponseDTO;
import com.example.model.Cart;
import com.example.model.CartItem;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Mapper for Cart entity and DTOs
 */
@Component
public class CartMapper {

    public CartItem toCartItem(CartItemRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        CartItem item = new CartItem();
        item.setProductId(dto.getProductId());
        item.setQuantity(dto.getQuantity());

        return item;
    }

    public CartResponseDTO toResponseDTO(Cart entity) {
        if (entity == null) {
            return null;
        }

        CartResponseDTO dto = new CartResponseDTO();
        dto.setUserId(entity.getUserId());
        dto.setTotalPrice(entity.getTotalPrice());

        // Map cart items
        if (entity.getItems() != null) {
            dto.setItems(entity.getItems().stream()
                    .map(this::mapCartItemToDTO)
                    .collect(Collectors.toList()));
        }

        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        return dto;
    }

    private CartResponseDTO.CartItemDTO mapCartItemToDTO(CartItem item) {
        if (item == null) {
            return null;
        }

        CartResponseDTO.CartItemDTO dto = new CartResponseDTO.CartItemDTO();
        dto.setProductId(item.getProductId());
        dto.setProductName(item.getProductName());
        dto.setPrice(item.getPrice());
        dto.setQuantity(item.getQuantity());
        dto.setSubtotal(item.getSubtotal());

        return dto;
    }
}
