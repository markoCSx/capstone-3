package org.yearup.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;

import java.util.List;

@Service
public class CategoryService
{
    private final CategoryRepository categoryRepository;

    @Autowired
    public CategoryService(CategoryRepository categoryRepository)
    {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAllCategories()
    {
        // get all categories
        return this.categoryRepository.findAll();
    }

    public Category getById(int categoryId)
    {
        // get category by id
        return this.categoryRepository.findById(categoryId)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + categoryId));
    }

    public Category create(Category category)
    {
        // create a new category
        if (this.categoryRepository.findById(category.getCategoryId()).orElse(null) != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID was included, perhaps meant to PUT instead of POST");
        }

//        boolean nameExists = this.categoryRepository.existsByName(category.getName());
//        if (nameExists) {
//            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "That name already exists.");
//        }

        return this.categoryRepository.save(category);
    }

    public Category update(int categoryId, Category category)
    {
        // update category and return the updated category
        if (this.categoryRepository.findById(category.getCategoryId()).orElse(null) != null){
            if (category.getCategoryId() != categoryId){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID was included and does not match URL Path for a PUT");
            }
        }

        Category existingCategory = getById(categoryId);
        existingCategory.setName(category.getName());
        existingCategory.setDescription(category.getDescription());
        return this.categoryRepository.save(existingCategory);
    }

    public void delete(int categoryId)
    {
        // delete category
       Category deletedCategory = this.categoryRepository.findById(categoryId)
               .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + categoryId));
       this.categoryRepository.delete(deletedCategory);
    }
}
