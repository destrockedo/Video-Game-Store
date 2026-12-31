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
        // Uses a fake repository so it can be tested
        productRepository = mock(ProductRepository.class);
        productService = new ProductService(productRepository);
    }

    // Build a small game with test feilds only usable here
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
        // One feature game and one normal, both should appear when returning all
        Product first = game(1, "25.00", "RPG", false);
        Product second = game(2, "60.00", "Action", true);
        when(productRepository.findAll()).thenReturn(List.of(first, second));

        List<Product> result = productService.search(null, null, null, null);

        // Verifys that both featured and normal games are return
        assertEquals(List.of(first, second), result);
    }

    @Test
    void search_appliesFiltersAloneAndTogether()
    {
        // sample games with different feilds
        // and featured statuses to test the search filters
        Product low = game(1, "25.00", "RPG", false);
        Product high = game(2, "60.00", "RPG", true);
        Product cheap = game(3, "10.00", "RPG", true);
        Product pricey = game(4, "80.00", "RPG", true);
        Product other = game(5, "40.00", "Action", true);
        Product differentCategory = game(6, "35.00", "RPG", true);
        differentCategory.setCategoryId(2);

        // Tells fake repository which games to return when searching by category 1 or more.
        List<Product> category = List.of(low, high, cheap, pricey, other);
        when(productRepository.findByCategoryId(1)).thenReturn(category);
        when(productRepository.findAll()).thenReturn(
                List.of(low, high, cheap, pricey, other, differentCategory));

        //Setting min and max for test
        BigDecimal min = new BigDecimal("25.00");
        BigDecimal max = new BigDecimal("60.00");

        // Checking if different filters
        //Checkin if it belongsto 1 cat
        assertEquals(category, productService.search(1, null, null, null));
        assertEquals(List.of(low, high, pricey, other, differentCategory),
                productService.search(null, min, null, null));
        assertEquals(List.of(low, high, cheap, other, differentCategory),
                productService.search(null, null, max, null));
        assertEquals(List.of(low, high, cheap, pricey, differentCategory),
                productService.search(null, null, null, "rpg"));

        // testing all filter working together with both price limits
        assertEquals(List.of(low, high), productService.search(1, min, max, "rpg"));
        //making sure and empty list is returned if nothing mathces
        assertEquals(List.of(), productService.search(1, min, max, "Puzzle"));
    }
    @Test
    void update_savesNewStockOnTheExistingGame()
    {
        //  rep "Existing game"
        Product existing = game(1, "25.00", "RPG", false);
        existing.setStock(10);

        // sims a put request with updated info
        Product request = game(0, "30.00", "RPG", true);
        request.setStock(4);
        request.setDescription("Updated edition");

        // Tells fake repository to return existing game when finding id 1 and return again after save
        when(productRepository.findById(1)).thenReturn(Optional.of(existing));
        when(productRepository.save(existing)).thenReturn(existing);

        // Call update meth
        Product updated = productService.update(1, request);

        // verifying the save of existing game
        verify(productRepository).save(existing);
        //checks if id still 1
        assertEquals(1, updated.getProductId());
        //checks if 10 chaned to 4
        assertEquals(4, existing.getStock());
        // check if everything else was also updated
        assertEquals(new BigDecimal("30.00"), updated.getPrice());
        assertEquals("Updated edition", updated.getDescription());
    }
}