package uk.co.sainsburys.interview.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import uk.co.sainsburys.interview.client.ProductsClient;
import uk.co.sainsburys.interview.client.model.Product;
import uk.co.sainsburys.interview.client.model.ProductPrice;
import uk.co.sainsburys.interview.controller.response.UnifiedProduct;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class ProductServiceTest {

    @Mock
    private ProductsClient productsClient;

    @InjectMocks
    private ProductService productService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetUnifiedProducts_Success() {
        // Given
        Set<Product> products = Set.of(
                new Product(1, "BASIC", "Product 1", "http://url1.com"),
                new Product(2, "PREMIUM", "Product 2", "http://url2.com")
        );
        Set<ProductPrice> prices = Set.of(
                new ProductPrice(1, 10.5, "kg", 1),
                new ProductPrice(2, 20.0, "g", 100)
        );

        when(productsClient.getProducts()).thenReturn(products);
        when(productsClient.getProductsPrices()).thenReturn(prices);

        // When
        List<UnifiedProduct> result = productService.getUnifiedProducts(null);

        // Then
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(p -> p.productUid() == 1));
        assertTrue(result.stream().anyMatch(p -> p.productUid() == 2));
    }

    @Test
    void testGetUnifiedProducts_WithTypeFilter() {
        // Given
        Set<Product> products = Set.of(
                new Product(1, "BASIC", "Product 1", "http://url1.com"),
                new Product(2, "PREMIUM", "Product 2", "http://url2.com"),
                new Product(3, "BASIC", "Product 3", "http://url3.com")
        );
        Set<ProductPrice> prices = Set.of(
                new ProductPrice(1, 10.5, "kg", 1),
                new ProductPrice(2, 20.0, "g", 100),
                new ProductPrice(3, 15.0, "kg", 1)
        );

        when(productsClient.getProducts()).thenReturn(products);
        when(productsClient.getProductsPrices()).thenReturn(prices);

        // When
        List<UnifiedProduct> result = productService.getUnifiedProducts("BASIC");

        // Then
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(p -> p.productType().equals("BASIC")));
    }

    @Test
    void testGetUnifiedProducts_WithNonExistentType() {
        // Given
        Set<Product> products = Set.of(
                new Product(1, "BASIC", "Product 1", "http://url1.com"),
                new Product(2, "PREMIUM", "Product 2", "http://url2.com")
        );
        Set<ProductPrice> prices = Set.of(
                new ProductPrice(1, 10.5, "kg", 1),
                new ProductPrice(2, 20.0, "g", 100)
        );

        when(productsClient.getProducts()).thenReturn(products);
        when(productsClient.getProductsPrices()).thenReturn(prices);

        // When
        List<UnifiedProduct> result = productService.getUnifiedProducts("NONEXISTENT");

        // Then
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetUnifiedProducts_OnlyProductsWithPrices() {
        // Given
        Set<Product> products = Set.of(
                new Product(1, "BASIC", "Product 1", "http://url1.com"),
                new Product(2, "PREMIUM", "Product 2", "http://url2.com"),
                new Product(3, "BASIC", "Product 3", "http://url3.com")
        );
        Set<ProductPrice> prices = Set.of(
                new ProductPrice(1, 10.5, "kg", 1),
                new ProductPrice(2, 20.0, "g", 100)
                // Product 3 has no price
        );

        when(productsClient.getProducts()).thenReturn(products);
        when(productsClient.getProductsPrices()).thenReturn(prices);

        // When
        List<UnifiedProduct> result = productService.getUnifiedProducts(null);

        // Then
        assertEquals(2, result.size());
        assertTrue(result.stream().noneMatch(p -> p.productUid() == 3));
    }

    @Test
    void testGetUnifiedProducts_CorrectMapping() {
        // Given
        Set<Product> products = Set.of(
                new Product(1, "BASIC", "Test Product", "http://test.com")
        );
        Set<ProductPrice> prices = Set.of(
                new ProductPrice(1, 15.63, "kg", 1)
        );

        when(productsClient.getProducts()).thenReturn(products);
        when(productsClient.getProductsPrices()).thenReturn(prices);

        // When
        List<UnifiedProduct> result = productService.getUnifiedProducts(null);

        // Then
        assertEquals(1, result.size());
        UnifiedProduct product = result.get(0);
        assertEquals(1, product.productUid());
        assertEquals("BASIC", product.productType());
        assertEquals("Test Product", product.name());
        assertEquals("http://test.com", product.fullUrl());
        assertEquals(15.63, product.unitPrice());
        assertEquals("kg", product.unitPriceMeasure());
        assertEquals(1, product.unitPriceMeasureAmount());
    }

    @Test
    void testGetUnifiedProducts_EmptyType() {
        // Given
        Set<Product> products = Set.of(
                new Product(1, "BASIC", "Product 1", "http://url1.com")
        );
        Set<ProductPrice> prices = Set.of(
                new ProductPrice(1, 10.5, "kg", 1)
        );

        when(productsClient.getProducts()).thenReturn(products);
        when(productsClient.getProductsPrices()).thenReturn(prices);

        // When
        List<UnifiedProduct> result = productService.getUnifiedProducts("");

        // Then
        assertEquals(1, result.size());
    }
}
