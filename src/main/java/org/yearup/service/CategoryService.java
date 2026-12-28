package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;

import java.util.List;

@Service
public class CategoryService
{
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository)
    {
        this.categoryRepository = categoryRepository;
    }

    // Return every catagory in database
    public List<Category> getAllCategories()
    {
        // get all categories
        return categoryRepository.findAll();
    }

    // A missing category becomes null so the controller can return 404.
    public Category getById(int categoryId)
    {
        // get category by id
        return categoryRepository.findById(categoryId).orElse(null);
    }

    public Category create(Category category)
    {
        // create a new category
        // Ignore a supplied ID so POST always inserts a new row.
        category.setCategoryId(0);
        return categoryRepository.save(category);
    }

    public Category update(int categoryId, Category category)
    {
        // update category and return the updated category
        // The URL decides which row changes.
        Category existing = getById(categoryId);

        if (existing == null)
        {
            return null;
        }

        existing.setName(category.getName());
        existing.setDescription(category.getDescription());
        return categoryRepository.save(existing);
    }

    // The controller checks that the category exists first.
    public void delete(int categoryId)
    {
        // delete category
        categoryRepository.deleteById(categoryId);

    }
}
