package uk.co.sainsburys.interview.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import uk.co.sainsburys.interview.controller.response.UnifiedProduct;
import uk.co.sainsburys.interview.service.ProductService;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductControllerTest {

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetProducts_NoTypeParameter() {
        // Given
        List<UnifiedProduct> mockProducts = Arrays.asList(
                new UnifiedProduct(1, "BASIC", "Product 1", "http://url1.com", 10.5, "kg", 1),
                new UnifiedProduct(2, "PREMIUM", "Product 2", "http://url2.com", 20.0, "g", 100)
        );
        when(productService.getUnifiedProducts(null)).thenReturn(mockProducts);

        // When
        ResponseEntity<List<UnifiedProduct>> response = productController.getProducts(null);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        verify(productService).getUnifiedProducts(null);
    }

    @Test
    void testGetProducts_WithTypeParameter() {
        // Given
        List<UnifiedProduct> mockProducts = Collections.singletonList(
                new UnifiedProduct(1, "BASIC", "Product 1", "http://url1.com", 10.5, "kg", 1)
        );
        when(productService.getUnifiedProducts("BASIC")).thenReturn(mockProducts);

        // When
        ResponseEntity<List<UnifiedProduct>> response = productController.getProducts("BASIC");

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("BASIC", response.getBody().get(0).productType());
        verify(productService).getUnifiedProducts("BASIC");
    }

    @Test
    void testGetProducts_NonExistentType() {
        // Given
        when(productService.getUnifiedProducts("NONEXISTENT")).thenReturn(Collections.emptyList());

        // When
        ResponseEntity<List<UnifiedProduct>> response = productController.getProducts("NONEXISTENT");

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
        verify(productService).getUnifiedProducts("NONEXISTENT");
    }

    @Test
    void testGetProducts_Returns200Status() {
        // Given
        List<UnifiedProduct> mockProducts = Collections.emptyList();
        when(productService.getUnifiedProducts(null)).thenReturn(mockProducts);

        // When
        ResponseEntity<List<UnifiedProduct>> response = productController.getProducts(null);

        // Then
        assertEquals(200, response.getStatusCodeValue());
    }

    @Test
    void testGetProducts_CorrectDataStructure() {
        // Given
        UnifiedProduct expectedProduct = new UnifiedProduct(
                6447344,
                "BASIC",
                "Sainsbury's Skin on ASC Scottish Salmon Fillets x2 240g",
                "https://www.sainsburys.co.uk/gol-ui/product/sainsburys-responsibly-sourced-scottish-salmon-fillet-x2-240g",
                15.63,
                "kg",
                1
        );
        when(productService.getUnifiedProducts(null)).thenReturn(Collections.singletonList(expectedProduct));

        // When
        ResponseEntity<List<UnifiedProduct>> response = productController.getProducts(null);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());

        UnifiedProduct actualProduct = response.getBody().get(0);
        assertEquals(expectedProduct.productUid(), actualProduct.productUid());
        assertEquals(expectedProduct.productType(), actualProduct.productType());
        assertEquals(expectedProduct.name(), actualProduct.name());
        assertEquals(expectedProduct.fullUrl(), actualProduct.fullUrl());
        assertEquals(expectedProduct.unitPrice(), actualProduct.unitPrice());
        assertEquals(expectedProduct.unitPriceMeasure(), actualProduct.unitPriceMeasure());
        assertEquals(expectedProduct.unitPriceMeasureAmount(), actualProduct.unitPriceMeasureAmount());
    }
}
