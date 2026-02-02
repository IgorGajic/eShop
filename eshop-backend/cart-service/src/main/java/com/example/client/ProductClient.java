package com.example.client;

import com.example.dto.ProductDTO;
import com.example.dto.response.ApiResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "PRODUCT-SERVICE")
public interface ProductClient {

    @GetMapping("/api/products/{id}")
    ApiResponseDTO<ProductDTO> getProductById(@PathVariable("id") String id);
}