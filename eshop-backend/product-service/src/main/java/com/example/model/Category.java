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
@Document(collection = "categories")
public class Category extends BaseEntity {

    @Indexed(unique = true)
    private String name;

    private String description;
    private String imageUrl;

    // For hierarchical categories (e.g., Electronics -> Laptops)
    private String parentCategoryId;
    private List<String> subCategoryIds = new ArrayList<>();

    private boolean active = true;
    private Integer displayOrder = 0;
}