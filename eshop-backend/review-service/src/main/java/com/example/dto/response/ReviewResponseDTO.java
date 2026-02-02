package com.example.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReviewResponseDTO {

    private String id;
    private String productId;
    private String productName;
    private String userId;
    private String userName;
    private Integer rating;
    private String title;
    private String comment;
    private List<String> imageUrls = new ArrayList<>();
    private boolean verified;
    private boolean approved;
    private Integer helpfulCount;
    private Integer notHelpfulCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}