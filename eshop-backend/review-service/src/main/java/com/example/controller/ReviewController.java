package com.example.controller;

import com.example.dto.request.ReviewRequestDTO;
import com.example.dto.response.ApiResponseDTO;
import com.example.dto.response.ReviewResponseDTO;
import com.example.mapper.ReviewMapper;
import com.example.model.Review;
import com.example.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
@Slf4j
public class ReviewController {

    private final ReviewService reviewService;
    private final ReviewMapper reviewMapper;

    @GetMapping
    public ResponseEntity<ApiResponseDTO<List<ReviewResponseDTO>>> getAllReviews() {
        log.info("Getting all reviews");
        List<ReviewResponseDTO> reviews = reviewService.getAllReviews().stream()
                .map(reviewMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponseDTO.success(reviews));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<ReviewResponseDTO>> getReviewById(@PathVariable String id) {
        log.info("Getting review by id: {}", id);
        Review review = reviewService.getReviewById(id)
                .orElseThrow(() -> new RuntimeException("Review not found"));
        return ResponseEntity.ok(ApiResponseDTO.success(reviewMapper.toResponseDTO(review)));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<ApiResponseDTO<List<ReviewResponseDTO>>> getReviewsByProductId(@PathVariable String productId) {
        log.info("Getting reviews for product: {}", productId);
        List<ReviewResponseDTO> reviews = reviewService.getReviewsByProductId(productId).stream()
                .map(reviewMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponseDTO.success(reviews));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponseDTO<List<ReviewResponseDTO>>> getReviewsByUserId(@PathVariable String userId) {
        log.info("Getting reviews by user: {}", userId);
        List<ReviewResponseDTO> reviews = reviewService.getReviewsByUserId(userId).stream()
                .map(reviewMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponseDTO.success(reviews));
    }

    @GetMapping("/pending")
    public ResponseEntity<ApiResponseDTO<List<ReviewResponseDTO>>> getPendingReviews() {
        log.info("Getting pending reviews");
        List<ReviewResponseDTO> reviews = reviewService.getPendingReviews().stream()
                .map(reviewMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponseDTO.success(reviews));
    }

    @PostMapping("/user/{userId}")
    public ResponseEntity<ApiResponseDTO<ReviewResponseDTO>> createReview(
            @PathVariable String userId,
            @Valid @RequestBody ReviewRequestDTO request) {
        log.info("Creating review for product: {}", request.getProductId());

        Review review = reviewMapper.toEntity(request, userId);
        Review savedReview = reviewService.createReview(review);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("Review created successfully", reviewMapper.toResponseDTO(savedReview)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<ReviewResponseDTO>> updateReview(
            @PathVariable String id,
            @Valid @RequestBody ReviewRequestDTO request) {
        log.info("Updating review with id: {}", id);

        Review review = reviewService.getReviewById(id)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        review.setRating(request.getRating());
        review.setTitle(request.getTitle());
        review.setComment(request.getComment());
        review.setImageUrls(request.getImageUrls());

        Review updatedReview = reviewService.updateReview(id, review);

        return ResponseEntity.ok(ApiResponseDTO.success("Review updated successfully", reviewMapper.toResponseDTO(updatedReview)));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<ApiResponseDTO<ReviewResponseDTO>> approveReview(@PathVariable String id) {
        log.info("Approving review: {}", id);
        Review review = reviewService.approveReview(id);
        return ResponseEntity.ok(ApiResponseDTO.success("Review approved", reviewMapper.toResponseDTO(review)));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ApiResponseDTO<ReviewResponseDTO>> rejectReview(@PathVariable String id) {
        log.info("Rejecting review: {}", id);
        Review review = reviewService.rejectReview(id);
        return ResponseEntity.ok(ApiResponseDTO.success("Review rejected", reviewMapper.toResponseDTO(review)));
    }

    @PutMapping("/{id}/helpful")
    public ResponseEntity<ApiResponseDTO<ReviewResponseDTO>> markHelpful(@PathVariable String id) {
        log.info("Marking review as helpful: {}", id);
        Review review = reviewService.incrementHelpfulCount(id);
        return ResponseEntity.ok(ApiResponseDTO.success("Marked as helpful", reviewMapper.toResponseDTO(review)));
    }

    @PutMapping("/{id}/not-helpful")
    public ResponseEntity<ApiResponseDTO<ReviewResponseDTO>> markNotHelpful(@PathVariable String id) {
        log.info("Marking review as not helpful: {}", id);
        Review review = reviewService.incrementNotHelpfulCount(id);
        return ResponseEntity.ok(ApiResponseDTO.success("Marked as not helpful", reviewMapper.toResponseDTO(review)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<Void>> deleteReview(@PathVariable String id) {
        log.info("Deleting review with id: {}", id);
        reviewService.deleteReview(id);
        return ResponseEntity.ok(ApiResponseDTO.success("Review deleted successfully", null));
    }
}