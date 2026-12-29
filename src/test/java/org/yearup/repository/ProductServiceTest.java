package org.yearup.repository;

import org.junit.jupiter.api.BeforeEach;
import org.yearup.models.Product;
import org.yearup.service.ProductService;
import java.math.BigDecimal;
import static org.mockito.Mockito.mock;


class ProductServiceTest
{
    private ProductRepository productRepository;
    private ProductService productService;

    @BeforeEach
    void setUp()
    {
        // Use a fresh fake repository so tests never touch MySQL.
        productRepository = mock(ProductRepository.class);
        productService = new ProductService(productRepository);
    }

    // Build a small game with only the fields used by these tests.
    private Product game(int id, String price, String subCategory, boolean featured)
    {
        Product game = new Product();
        game.setProductId(id);
        game.setCategoryId(1);
        game.setPrice(new BigDecimal(price));
        game.setSubCategory(subCategory);
        game.setFeatured(featured);
        return game;
    }

}