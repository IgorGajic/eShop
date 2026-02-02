package com.example.service;

import com.example.client.ProductClient;
import com.example.dto.ProductDTO;
import com.example.dto.response.ApiResponseDTO;
import com.example.model.Cart;
import com.example.model.CartItem;
import com.example.repository.CartRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartService {

    private final CartRepository cartRepository;
    private final ProductClient productClient;

    public Optional<Cart> getCartByUserId(String userId) {
        log.info("Fetching cart for user id: {}", userId);
        return cartRepository.findByUserId(userId);
    }

    public Cart getOrCreateCart(String userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setUserId(userId);
                    return cartRepository.save(cart);
                });
    }

    public Cart addItemToCart(String userId, String productId, Integer quantity) {
        log.info("Adding product {} to cart for user {}", productId, userId);

        Cart cart = getOrCreateCart(userId);

        // 1. Dobavljanje preko wrappera
        ApiResponseDTO<ProductDTO> response = productClient.getProductById(productId);

        if (response == null || response.getData() == null) {
            throw new RuntimeException("Product not found in Product-Service");
        }

        ProductDTO productDTO = response.getData();

        // 2. Određivanje cene (Prioritet ima discountPrice)
        BigDecimal priceToUse = (productDTO.getDiscountPrice() != null && productDTO.getDiscountPrice().compareTo(BigDecimal.ZERO) > 0)
                ? productDTO.getDiscountPrice()
                : productDTO.getPrice();

        if (priceToUse == null) {
            throw new RuntimeException("Product price is missing from Product-Service data!");
        }

        // 3. Provera da li item već postoji u korpi
        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
            item.calculateSubtotal();
        } else {
            CartItem cartItem = new CartItem();
            cartItem.setProductId(productDTO.getId());
            cartItem.setProductName(productDTO.getName());

            // Safe image check
            if (productDTO.getImageUrls() != null && !productDTO.getImageUrls().isEmpty()) {
                cartItem.setProductImage(productDTO.getImageUrls().get(0));
            }

            cartItem.setPrice(productDTO.getPrice());
            cartItem.setDiscountPrice(productDTO.getDiscountPrice());
            cartItem.setQuantity(quantity);
            cartItem.calculateSubtotal(); // Ovo sada neće pući jer je priceToUse proveren
            cart.getItems().add(cartItem);
        }

        cart.calculateTotals();
        return cartRepository.save(cart);
    }

    public Cart updateItemQuantity(String userId, String productId, Integer quantity) {
        log.info("Updating quantity for product {} in cart for user {}", productId, userId);

        Cart cart = getOrCreateCart(userId);

        cart.getItems().stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst()
                .ifPresent(item -> {
                    item.setQuantity(quantity);
                    item.calculateSubtotal();
                });

        cart.calculateTotals();
        return cartRepository.save(cart);
    }

    public Cart removeItemFromCart(String userId, String productId) {
        log.info("Removing product {} from cart for user {}", productId, userId);

        Cart cart = getOrCreateCart(userId);
        cart.getItems().removeIf(item -> item.getProductId().equals(productId));
        cart.calculateTotals();

        return cartRepository.save(cart);
    }

    public void clearCart(String userId) {
        log.info("Clearing cart for user {}", userId);
        cartRepository.findByUserId(userId).ifPresent(cart -> {
            cart.getItems().clear();
            cart.calculateTotals();
            cartRepository.save(cart);
        });
    }

    public void deleteCart(String userId) {
        log.info("Deleting cart for user {}", userId);
        cartRepository.findByUserId(userId).ifPresent(cartRepository::delete);
    }
}