package com.projects.DreamShops.services.category;

import com.projects.DreamShops.dtos.CategoryDto;
import com.projects.DreamShops.models.Category;

import java.util.List;

public interface CategoryServiceInterface {

    Category getCategoryById(Long categoryId);
    Category getCategoryByName(String categoryName);
    List<Category> getAllCategories();
    Category addCategory(Category category);


    Category updateCategory(Long categoryId, Category category);

    void deleteCategoryById(Long categoryId);

    CategoryDto convertToDto(Category category);

    List<CategoryDto> getConvertedCategories(List<Category> categoryList);
}
