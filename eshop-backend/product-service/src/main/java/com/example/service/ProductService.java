package com.example.service;

import com.example.model.Product;
import com.example.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;

    @Cacheable("products")
    public List<Product> getAllProducts() {
        log.info("Fetching all products from database");
        return productRepository.findByDeletedFalseAndActiveTrue();
    }

    @Cacheable(value = "products", key = "#id")
    public Optional<Product> getProductById(String id) {
        log.info("Fetching product with id: {}", id);
        return productRepository.findById(id);
    }

    @CacheEvict(value = "products", allEntries = true)
    public Product createProduct(Product product) {
        log.info("Creating new product: {}", product.getName());
        return productRepository.save(product);
    }

    @CacheEvict(value = "products", allEntries = true)
    public Product updateProduct(String id, Product product) {
        log.info("Updating product with id: {}", id);
        product.setId(id);
        return productRepository.save(product);
    }

    @CacheEvict(value = "products", allEntries = true)
    public void deleteProduct(String id) {
        log.info("Soft deleting product with id: {}", id);
        productRepository.findById(id).ifPresent(product -> {
            product.setDeleted(true);
            productRepository.save(product);
        });
    }

    public List<Product> searchProducts(String query) {
        log.info("Searching products with query: {}", query);
        return productRepository.searchByName(query);
    }
}