package com.example.repository;

import com.example.model.Product;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends MongoRepository<Product, String> {

    Optional<Product> findBySku(String sku);

    List<Product> findByDeletedFalse();

    List<Product> findByDeletedFalseAndActiveTrue();

    List<Product> findByCategoryIdAndDeletedFalse(String categoryId);

    List<Product> findByCategoryIdAndDeletedFalseAndActiveTrue(String categoryId);

    List<Product> findByBrandAndDeletedFalseAndActiveTrue(String brand);

    List<Product> findByFeaturedTrueAndDeletedFalseAndActiveTrue();

    List<Product> findByPriceBetweenAndDeletedFalseAndActiveTrue(BigDecimal minPrice, BigDecimal maxPrice);

    @Query("{ 'name': { $regex: ?0, $options: 'i' }, 'deleted': false, 'active': true }")
    List<Product> searchByName(String name);

    @Query("{ $or: [ { 'name': { $regex: ?0, $options: 'i' } }, { 'description': { $regex: ?0, $options: 'i' } }, { 'brand': { $regex: ?0, $options: 'i' } }, { 'tags': { $regex: ?0, $options: 'i' } } ], 'deleted': false, 'active': true }")
    List<Product> searchByKeyword(String keyword);

    Long countByCategoryIdAndDeletedFalseAndActiveTrue(String categoryId);

    List<Product> findTop10ByDeletedFalseAndActiveTrueOrderByRatingDesc();
}