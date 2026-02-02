package com.example.repository;

import com.example.model.Category;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends MongoRepository<Category, String> {

    Optional<Category> findByName(String name);

    List<Category> findByDeletedFalse();

    List<Category> findByDeletedFalseAndActiveTrue();

    List<Category> findByParentCategoryIdAndDeletedFalse(String parentCategoryId);

    List<Category> findByParentCategoryIdIsNullAndDeletedFalse();

    List<Category> findByActiveTrueAndDeletedFalseOrderByDisplayOrderAsc();
}