package org.yearup.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.yearup.models.Product;
import org.yearup.service.ProductService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class ProductServiceTest
{
    private ProductRepository productRepository;
    private ProductService productService;

    @BeforeEach
    void setUp()
    {
        // Uses a fake repository so it can be tested.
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

    @Test
    void searchWithoutFilters_returnsAllGames()
    {
        // One featured game and one ordinary game should both appear.
        Product first = game(1, "25.00", "RPG", false);
        Product second = game(2, "60.00", "Action", true);
        when(productRepository.findAll()).thenReturn(List.of(first, second));

        List<Product> result = productService.search(null, null, null, null);

        assertEquals(List.of(first, second), result);
    }

    @Test
    void search_appliesFiltersAloneAndTogether()
    {
        Product low = game(1, "25.00", "RPG", false);
        Product high = game(2, "60.00", "RPG", true);
        Product cheap = game(3, "10.00", "RPG", true);
        Product pricey = game(4, "80.00", "RPG", true);
        Product other = game(5, "40.00", "Action", true);
        Product differentCategory = game(6, "35.00", "RPG", true);
        differentCategory.setCategoryId(2);

        List<Product> category = List.of(low, high, cheap, pricey, other);
        when(productRepository.findByCategoryId(1)).thenReturn(category);
        when(productRepository.findAll()).thenReturn(
                List.of(low, high, cheap, pricey, other, differentCategory));

        BigDecimal min = new BigDecimal("25.00");
        BigDecimal max = new BigDecimal("60.00");

        // Checking if each filter
        assertEquals(category, productService.search(1, null, null, null));
        assertEquals(List.of(low, high, pricey, other, differentCategory),
                productService.search(null, min, null, null));
        assertEquals(List.of(low, high, cheap, other, differentCategory),
                productService.search(null, null, max, null));
        assertEquals(List.of(low, high, cheap, pricey, differentCategory),
                productService.search(null, null, null, "rpg"));

        // Both exact prices count. A different category must stay out.
        assertEquals(List.of(low, high), productService.search(1, min, max, "rpg"));
        assertEquals(List.of(), productService.search(1, min, max, "Puzzle"));
    }
    @Test
    void update_savesNewStockOnTheExistingGame()
    {
        // Simulate the database row and the incoming PUT body separately.
        Product existing = game(1, "25.00", "RPG", false);
        existing.setStock(10);

        Product request = game(0, "30.00", "RPG", true);
        request.setStock(4);
        request.setDescription("Updated edition");

        when(productRepository.findById(1)).thenReturn(Optional.of(existing));
        when(productRepository.save(existing)).thenReturn(existing);

        Product updated = productService.update(1, request);

        // Verify the same row was saved with the new stock and details.
        verify(productRepository).save(existing);
        assertEquals(1, updated.getProductId());
        assertEquals(4, existing.getStock());
        assertEquals(new BigDecimal("30.00"), updated.getPrice());
        assertEquals("Updated edition", updated.getDescription());
    }
}