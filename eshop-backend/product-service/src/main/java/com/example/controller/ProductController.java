package com.example.controller;

import com.example.dto.request.ProductRequestDTO;
import com.example.dto.response.ApiResponseDTO;
import com.example.dto.response.ProductResponseDTO;
import com.example.mapper.ProductMapper;
import com.example.model.Product;
import com.example.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    private final ProductService productService;
    private final ProductMapper productMapper;

    @GetMapping
    public ResponseEntity<ApiResponseDTO<List<ProductResponseDTO>>> getAllProducts() {
        log.info("Getting all products");
        List<ProductResponseDTO> products = productService.getAllProducts().stream()
                .map(productMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponseDTO.success(products));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<ProductResponseDTO>> getProductById(@PathVariable String id) {
        log.info("Getting product by id: {}", id);
        Product product = productService.getProductById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return ResponseEntity.ok(ApiResponseDTO.success(productMapper.toResponseDTO(product)));
    }

    @PostMapping
    public ResponseEntity<ApiResponseDTO<ProductResponseDTO>> createProduct(@Valid @RequestBody ProductRequestDTO request) {
        log.info("Creating new product: {}", request.getName());

        Product product = productMapper.toEntity(request);
        Product savedProduct = productService.createProduct(product);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("Product created successfully", productMapper.toResponseDTO(savedProduct)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<ProductResponseDTO>> updateProduct(
            @PathVariable String id,
            @Valid @RequestBody ProductRequestDTO request) {
        log.info("Updating product with id: {}", id);

        Product product = productMapper.toEntity(request);
        Product updatedProduct = productService.updateProduct(id, product);

        return ResponseEntity.ok(ApiResponseDTO.success("Product updated successfully", productMapper.toResponseDTO(updatedProduct)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<Void>> deleteProduct(@PathVariable String id) {
        log.info("Deleting product with id: {}", id);
        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponseDTO.success("Product deleted successfully", null));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponseDTO<List<ProductResponseDTO>>> searchProducts(@RequestParam String query) {
        log.info("Searching products with query: {}", query);
        List<ProductResponseDTO> products = productService.searchProducts(query).stream()
                .map(productMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponseDTO.success(products));
    }

    @GetMapping("/{id}/exists")
    public ResponseEntity<Boolean> productExists(@PathVariable String id) {
        return ResponseEntity.ok(productService.getProductById(id).isPresent());
    }
}
