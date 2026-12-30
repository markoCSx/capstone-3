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
        return this.categoryRepository.findById(categoryId).orElse(null);
    }

    boolean nameExists (String categoryName) {
        return getAllCategories().stream()
                .anyMatch(c -> c.getName().equalsIgnoreCase(categoryName));
    }

    public Category create(Category category)
    {
        // create a new category
        Category categoryById = this.categoryRepository.findById(category.getCategoryId()).orElse(null);
        if (categoryById != null) {
            return null;
        }
        if (nameExists(category.getName())) {
            return null;
        }
        return this.categoryRepository.save(category);
    }

    public Category update(int categoryId, Category category)
    {
        // update category and return the updated category
        //Check to see if id came with the body and if it matches the url
        if (category.getCategoryId() != 0 && category.getCategoryId() != categoryId) {
            return null;
        }
        Category existingCategory = getById(categoryId);
        existingCategory.setName(category.getName());
        existingCategory.setDescription(category.getDescription());
        return this.categoryRepository.save(existingCategory);
    }

    public boolean delete(int categoryId)
    {
        // delete category
       Category deletedCategory = this.categoryRepository.findById(categoryId).orElse(null);
       if (deletedCategory == null) {
           return false;
       }
       this.categoryRepository.delete(deletedCategory);
       return true;
    }
}
