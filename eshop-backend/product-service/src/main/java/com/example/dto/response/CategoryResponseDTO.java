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
public class CategoryResponseDTO {

    private String id;
    private String name;
    private String description;
    private String imageUrl;
    private String parentCategoryId;
    private String parentCategoryName;
    private List<String> subCategoryIds = new ArrayList<>();
    private List<String> subCategoryNames = new ArrayList<>();
    private boolean active;
    private Integer displayOrder;
    private Integer productCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}