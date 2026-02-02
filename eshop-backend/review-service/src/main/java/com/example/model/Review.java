package com.example.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "reviews")
public class Review extends BaseEntity {

    @Indexed
    private String productId;

    @Indexed
    private String userId;

    private String userName; // Cached for display

    private Integer rating; // 1-5 stars
    private String title;
    private String comment;

    private List<String> imageUrls = new ArrayList<>();

    private boolean verified = false; // Verified purchase
    private boolean approved = true;  // Moderation status

    private Integer helpfulCount = 0;
    private Integer notHelpfulCount = 0;
}