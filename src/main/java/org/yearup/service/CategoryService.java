package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;

import java.util.List;

// Tells Spring to create and manage this service
// so it can be injected into other classes.
@Service
public class CategoryService
{
    //categoryRepository communicates with database
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository)
    {
        this.categoryRepository = categoryRepository;
    }

    // Return every category in database
    public List<Category> getAllCategories()
    {
        // gets all categories
        return categoryRepository.findAll();
    }

    // A missing category becomes null so the controller can return 404.
    public Category getById(int categoryId)
    {
        // get category by id else return null
        return categoryRepository.findById(categoryId).orElse(null);
    }

    public Category create(Category category)
    {
        // Reset the ID to 0 so JPA treats this as a new category
        //Sql will automatically gen a new id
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
