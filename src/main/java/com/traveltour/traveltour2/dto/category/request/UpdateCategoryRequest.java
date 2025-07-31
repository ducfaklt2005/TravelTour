package com.traveltour.traveltour2.dto.category.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateCategoryRequest {

    @Size(min = 3, max = 100, message = "Category name must be between 3 and 100 characters")
    private String categoryName;

    private String description;

    private String icon;

    private Boolean isActive;
}
