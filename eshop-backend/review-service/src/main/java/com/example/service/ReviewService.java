package com.example.service;

import com.example.client.ProductClient;
import com.example.dto.ProductDTO;
import com.example.model.Review;
import com.example.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductClient productClient;

    public List<Review> getAllReviews() {
        log.info("Fetching all reviews");
        return reviewRepository.findByDeletedFalse();
    }

    public Optional<Review> getReviewById(String id) {
        log.info("Fetching review with id: {}", id);
        return reviewRepository.findById(id);
    }

    public List<Review> getReviewsByProductId(String productId) {
        log.info("Fetching reviews for product id: {}", productId);
        return reviewRepository.findByProductIdAndDeletedFalseAndApprovedTrue(productId);
    }

    public List<Review> getReviewsByUserId(String userId) {
        log.info("Fetching reviews by user id: {}", userId);
        return reviewRepository.findByUserIdAndDeletedFalse(userId);
    }

    public List<Review> getPendingReviews() {
        log.info("Fetching pending reviews for moderation");
        return reviewRepository.findByApprovedFalseAndDeletedFalse();
    }

    public Review createReview(Review review) {
        log.info("Creating new review for product: {}", review.getProductId());

        Review savedReview = reviewRepository.save(review);

        // Update product rating
        updateProductRating(review.getProductId());

        return savedReview;
    }

    public Review updateReview(String id, Review review) {
        log.info("Updating review with id: {}", id);

        Review existingReview = reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        review.setId(id);
        review.setProductId(existingReview.getProductId());
        review.setUserId(existingReview.getUserId());

        Review savedReview = reviewRepository.save(review);

        // Update product rating
        updateProductRating(existingReview.getProductId());

        return savedReview;
    }

    public Review approveReview(String id) {
        log.info("Approving review with id: {}", id);

        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        review.setApproved(true);
        return reviewRepository.save(review);
    }

    public Review rejectReview(String id) {
        log.info("Rejecting review with id: {}", id);

        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        review.setApproved(false);
        return reviewRepository.save(review);
    }

    public void deleteReview(String id) {
        log.info("Soft deleting review with id: {}", id);

        reviewRepository.findById(id).ifPresent(review -> {
            String productId = review.getProductId();
            review.setDeleted(true);
            reviewRepository.save(review);

            // Update product rating after deletion
            updateProductRating(productId);
        });
    }

    public Review incrementHelpfulCount(String reviewId) {
        log.info("Incrementing helpful count for review: {}", reviewId);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        review.setHelpfulCount(review.getHelpfulCount() + 1);
        return reviewRepository.save(review);
    }

    public Review incrementNotHelpfulCount(String reviewId) {
        log.info("Incrementing not helpful count for review: {}", reviewId);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        review.setNotHelpfulCount(review.getNotHelpfulCount() + 1);
        return reviewRepository.save(review);
    }

    private void updateProductRating(String productId) {
        log.info("Updating product rating for product: {}", productId);

        List<Review> reviews = reviewRepository.findByProductIdAndDeletedFalseAndApprovedTrue(productId);

        if (reviews.isEmpty()) {
            return;
        }

        double averageRating = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);

        ProductDTO productDTO = productClient.getProductById(productId).getData();

        productDTO.setRating(Math.round(averageRating * 10.0) / 10.0);
        productDTO.setReviewCount(reviews.size());

        productClient.updateProduct(productId, productDTO);
    }
}