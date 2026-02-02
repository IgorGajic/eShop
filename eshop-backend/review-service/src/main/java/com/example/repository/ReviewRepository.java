package com.example.repository;

import com.example.model.Review;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends MongoRepository<Review, String> {

    List<Review> findByProductId(String productId);

    List<Review> findByProductIdAndDeletedFalse(String productId);

    List<Review> findByProductIdAndDeletedFalseAndApprovedTrue(String productId);

    List<Review> findByUserId(String userId);

    List<Review> findByUserIdAndDeletedFalse(String userId);

    List<Review> findByDeletedFalse();

    List<Review> findByApprovedFalseAndDeletedFalse();

    List<Review> findByApprovedTrueAndDeletedFalse();

    Optional<Review> findByProductIdAndUserId(String productId, String userId);

    boolean existsByProductIdAndUserId(String productId, String userId);

    Long countByProductIdAndDeletedFalseAndApprovedTrue(String productId);

    List<Review> findByProductIdAndRatingAndDeletedFalseAndApprovedTrue(String productId, Integer rating);
}