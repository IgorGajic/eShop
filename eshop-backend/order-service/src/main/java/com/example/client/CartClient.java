package com.example.client;

import com.example.dto.CartDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "CART-SERVICE")
public interface CartClient {

    @GetMapping("/api/cart/{userId}")
    CartDTO getCartByUserId(@PathVariable("userId") String userId);

    @DeleteMapping("/api/cart/{userId}/clear")
    void clearCart(@PathVariable("userId") String userId);
}