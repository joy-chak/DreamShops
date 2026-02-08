package com.projects.DreamShops.controllers;


import com.projects.DreamShops.dtos.CategoryDto;
import com.projects.DreamShops.exceptions.AlreadyExistsException;
import com.projects.DreamShops.exceptions.ResourceNotFoundException;
import com.projects.DreamShops.models.Category;
import com.projects.DreamShops.responses.ApiResponse;
import com.projects.DreamShops.services.category.CategoryServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@RequiredArgsConstructor
@RestController
@RequestMapping("${api.prefix}/categories")
public class CategoryController {


    private final CategoryServiceInterface categoryService;


    @GetMapping("/all")
    public ResponseEntity<ApiResponse> getAllCategories(){
        try {
            List<Category> categoryList = categoryService.getAllCategories();
            List<CategoryDto> convertedCategory = categoryService.getConvertedCategories(categoryList);
            return ResponseEntity.ok(new ApiResponse("Found!", convertedCategory));
        } catch (Exception e) {
            return ResponseEntity.status(INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("Error:", INTERNAL_SERVER_ERROR));
        }
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse> addCategory(
            @RequestBody Category category) {
        try {
            Category newCategory = categoryService.addCategory(category);
            var categoryDto = categoryService.convertToDto(newCategory);
            return ResponseEntity.ok(new ApiResponse("Success", categoryDto));
        } catch (AlreadyExistsException e) {
            return ResponseEntity.status(INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }


    @GetMapping("/category/{categoryId}/category")
    public ResponseEntity<ApiResponse> getCategoryById(
            @PathVariable Long categoryId) {
        try {
            Category category = categoryService.getCategoryById(categoryId);
            var categoryDto = categoryService.convertToDto(category);
            return  ResponseEntity.ok(new ApiResponse("Found!", categoryDto));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/category/{categoryName}/category")
    public ResponseEntity<ApiResponse> getCategoryByName(
            @PathVariable String categoryName) {
        try {
            Category category = categoryService.getCategoryByName(categoryName);
            var categoryDto = categoryService.convertToDto(category);
            return ResponseEntity.ok(new ApiResponse("Found", categoryDto));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }

    }

    @DeleteMapping("/category/{categoryId}/category")
    public ResponseEntity<ApiResponse> deleteCategoryById(
            @PathVariable Long categoryId) {

        try {
            categoryService.deleteCategoryById(categoryId);

            return ResponseEntity.ok(new ApiResponse("Success", null));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }


    }

    @PutMapping("category/{categoryId}/update")
    public ResponseEntity<ApiResponse> updateCategory(
            @PathVariable Long categoryId,
            @RequestBody Category category) {

        try {
            Category updatedCategory = categoryService.updateCategory(categoryId, category);
            var categoryDto = categoryService.convertToDto(updatedCategory);
            return ResponseEntity.ok(new ApiResponse("Success", categoryDto));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }
}
