package org.yearup.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Category;
import org.yearup.models.Product;
import org.yearup.service.CategoryService;
import org.yearup.service.ProductService;

import java.util.List;

// REST controller
@RestController
// http://localhost:8080/categories
@RequestMapping("/categories")
//cross site origin requests
@CrossOrigin
public class CategoriesController
{
    private final CategoryService categoryService;
    private final ProductService productService;


    // Autowired constructor injects the categoryService and productService
    // Spring supplies both services when it creates this controller
    @Autowired
    public CategoriesController(CategoryService categoryService,
                                ProductService productService)
    {
        this.categoryService = categoryService;
        this.productService = productService;
    }

    // Anyone can browse the category list
    @GetMapping
    @PreAuthorize("permitAll()")
    public List<Category> getAll()
    {
        // find and return all categories
        return categoryService.getAllCategories();

    }

    @GetMapping("/{id}")
    @PreAuthorize("permitAll()")
    public Category getById(@PathVariable int id)
    {
        // get the category by id
        Category category = categoryService.getById(id);

        // A missing category should give a 404 response
        if (category == null)
        {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No category with id " + id);
        }

        return category;
    }

    // http://localhost:8080/categories/1/products
    @GetMapping("{categoryId}/products")
    @PreAuthorize("permitAll()")
    public List<Product> getProductsById(@PathVariable int categoryId)
    {
        // get a list of product by categoryId
        // An existing category can have zero games.
        if (categoryService.getById(categoryId) == null)
        {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No category with id " + categoryId);
        }

        return productService.listByCategoryId(categoryId);
    }


    // Only admins can create, change or remove categories
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Category> addCategory(@RequestBody Category category)
    {
        Category saved = categoryService.create(category);
        // inserts the category and return it with status 201 Created
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Category updateCategory(@PathVariable int id, @RequestBody Category category)
    {
        // The URL provides the category ID.
        // The request body provides the updated information.
        Category updated = categoryService.update(id, category);

        // Return 404 if the category doesn't exist.
        if (updated == null)
        {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No category with id " + id);
        }
        // update the category by id and return the updated category 200 Ok
        return updated;
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCategory(@PathVariable int id)
    {
        // Check if the category exists before deleting it
        // else a missing category could still return 204
        if (categoryService.getById(id) == null)
        {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No category with id " + id);
        }

        categoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
