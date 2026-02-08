package com.projects.DreamShops.services.category;


import com.projects.DreamShops.dtos.CategoryDto;
import com.projects.DreamShops.exceptions.AlreadyExistsException;
import com.projects.DreamShops.exceptions.ResourceNotFoundException;
import com.projects.DreamShops.models.Category;
import com.projects.DreamShops.repositories.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor// this results in constructor injection
public class CategoryService implements CategoryServiceInterface {

    private final CategoryRepository categoryRepository;

    @Override
    public Category getCategoryById(Long categoryId) {
       return categoryRepository.findById(categoryId)
                .orElseThrow(()-> new ResourceNotFoundException("Category not found!"));
    }

    @Override
    public Category getCategoryByName(String categoryName) {
        return categoryRepository.findByName(categoryName);
    }

    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    public Category addCategory(Category category) {
        return Optional.of(category).filter(c -> !categoryRepository.existsByName(category.getName()))
                .map(categoryRepository :: save)
                .orElseThrow(()-> new AlreadyExistsException(category.getName()+ "already exists."));
    }

    @Override
    public Category updateCategory(Long categoryId, Category category) {
        return Optional.ofNullable(getCategoryById(categoryId))
                .map(oldCategory -> {
                    oldCategory.setName(category.getName());
                    return categoryRepository.save(oldCategory);
                }).orElseThrow( ()->
                        new ResourceNotFoundException("Category not Found!"));
    }

    @Override
    public void deleteCategoryById(Long categoryId) {
        categoryRepository.findById(categoryId).ifPresentOrElse(categoryRepository :: delete,
                ()-> new ResourceNotFoundException("Category not found!"));
    }

    @Override
    public CategoryDto convertToDto(Category category){
        CategoryDto categoryDto = new CategoryDto();

        categoryDto.setId(category.getId());
        categoryDto.setName(category.getName());

        return categoryDto;
    }

    @Override
    public List<CategoryDto> getConvertedCategories(List<Category> categoryList){

        return categoryList.stream()
                .map(this :: convertToDto)
                .toList();
    }
}
