package com.example.client;

import com.example.dto.ProductDTO;
import com.example.dto.response.ApiResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "PRODUCT-SERVICE")
public interface ProductClient {

    @GetMapping("/api/products/{id}/exists")
    Boolean productExists(@PathVariable("id") String id);

    @GetMapping("/api/products/{id}")
    ApiResponseDTO<ProductDTO> getProductById(@PathVariable("id") String id);

    @PutMapping("/api/products/{id}")
    void updateProduct(@PathVariable("id") String id, @RequestBody ProductDTO productDTO);
}