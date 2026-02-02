package com.example.controller;

import com.example.dto.request.CartItemRequestDTO;
import com.example.dto.response.ApiResponseDTO;
import com.example.dto.response.CartResponseDTO;
import com.example.mapper.CartMapper;
import com.example.model.Cart;
import com.example.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
@Slf4j
public class CartController {

    private final CartService cartService;
    private final CartMapper cartMapper;

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponseDTO<CartResponseDTO>> getCart(@PathVariable String userId) {
        log.info("Getting cart for user: {}", userId);
        Cart cart = cartService.getOrCreateCart(userId);
        return ResponseEntity.ok(ApiResponseDTO.success(cartMapper.toResponseDTO(cart)));
    }

    @PostMapping("/{userId}/items")
    public ResponseEntity<ApiResponseDTO<CartResponseDTO>> addItemToCart(
            @PathVariable String userId,
            @Valid @RequestBody CartItemRequestDTO request) {
        log.info("Adding item to cart for user: {}", userId);
        Cart cart = cartService.addItemToCart(userId, request.getProductId(), request.getQuantity());
        return ResponseEntity.ok(ApiResponseDTO.success("Item added to cart", cartMapper.toResponseDTO(cart)));
    }

    @PutMapping("/{userId}/items/{productId}")
    public ResponseEntity<ApiResponseDTO<CartResponseDTO>> updateItemQuantity(
            @PathVariable String userId,
            @PathVariable String productId,
            @RequestParam Integer quantity) {
        log.info("Updating item quantity in cart for user: {}", userId);
        Cart cart = cartService.updateItemQuantity(userId, productId, quantity);
        return ResponseEntity.ok(ApiResponseDTO.success("Item quantity updated", cartMapper.toResponseDTO(cart)));
    }

    @DeleteMapping("/{userId}/items/{productId}")
    public ResponseEntity<ApiResponseDTO<CartResponseDTO>> removeItemFromCart(
            @PathVariable String userId,
            @PathVariable String productId) {
        log.info("Removing item from cart for user: {}", userId);
        Cart cart = cartService.removeItemFromCart(userId, productId);
        return ResponseEntity.ok(ApiResponseDTO.success("Item removed from cart", cartMapper.toResponseDTO(cart)));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<ApiResponseDTO<Void>> clearCart(@PathVariable String userId) {
        log.info("Clearing cart for user: {}", userId);
        cartService.clearCart(userId);
        return ResponseEntity.ok(ApiResponseDTO.success("Cart cleared", null));
    }
}