package com.example.mapper;

import com.example.dto.request.ReviewRequestDTO;
import com.example.dto.response.ReviewResponseDTO;
import com.example.model.Review;
import org.springframework.stereotype.Component;

/**
 * Mapper for Review entity and DTOs
 */
@Component
public class ReviewMapper {

    public Review toEntity(ReviewRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        Review review = new Review();
        review.setProductId(dto.getProductId());
        review.setRating(dto.getRating());
        review.setTitle(dto.getTitle());
        review.setComment(dto.getComment());
        return review;
    }

    public Review toEntity(ReviewRequestDTO dto, String userId) {
        if (dto == null) {
            return null;
        }

        Review review = new Review();
        review.setProductId(dto.getProductId());
        review.setRating(dto.getRating());
        review.setTitle(dto.getTitle());
        review.setComment(dto.getComment());
        review.setUserId(userId);
        return review;
    }

    public ReviewResponseDTO toResponseDTO(Review entity) {
        if (entity == null) {
            return null;
        }

        ReviewResponseDTO dto = new ReviewResponseDTO();
        dto.setId(entity.getId());
        dto.setProductId(entity.getProductId());
        dto.setUserId(entity.getUserId());
        dto.setUserName(entity.getUserName());
        dto.setRating(entity.getRating());
        dto.setTitle(entity.getTitle());
        dto.setComment(entity.getComment());
        dto.setVerified(entity.isVerified());
        dto.setApproved(entity.isApproved());
        dto.setHelpfulCount(entity.getHelpfulCount());
        dto.setNotHelpfulCount(entity.getNotHelpfulCount());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        return dto;
    }

    public void updateEntityFromDTO(Review entity, ReviewRequestDTO dto) {
        if (entity == null || dto == null) {
            return;
        }

        entity.setRating(dto.getRating());
        entity.setTitle(dto.getTitle());
        entity.setComment(dto.getComment());
    }
}
