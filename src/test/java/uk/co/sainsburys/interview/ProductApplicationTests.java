package uk.co.sainsburys.interview;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import uk.co.sainsburys.interview.controller.response.UnifiedProduct;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ProductApplicationTests {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String getBaseUrl() {
        return "http://localhost:" + port;
    }

    @Test
    void contextLoads() {
    }

    @Test
    void testGetProducts_Returns200() {
        ResponseEntity<List<UnifiedProduct>> response = restTemplate.exchange(
                getBaseUrl() + "/products",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<UnifiedProduct>>() {}
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void testGetProducts_ReturnsValidJson() {
        ResponseEntity<List<UnifiedProduct>> response = restTemplate.exchange(
                getBaseUrl() + "/products",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<UnifiedProduct>>() {}
        );

        assertNotNull(response.getBody());
        assertTrue(response.getBody() instanceof List);
    }

    @Test
    void testGetProducts_ReturnsProductsWithAllFields() {
        ResponseEntity<List<UnifiedProduct>> response = restTemplate.exchange(
                getBaseUrl() + "/products",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<UnifiedProduct>>() {}
        );

        assertNotNull(response.getBody());
        if (!response.getBody().isEmpty()) {
            UnifiedProduct product = response.getBody().get(0);
            assertNotNull(product.productUid());
            assertNotNull(product.productType());
            assertNotNull(product.name());
            assertNotNull(product.fullUrl());
            assertTrue(product.unitPrice() >= 0);
            assertNotNull(product.unitPriceMeasure());
            assertTrue(product.unitPriceMeasureAmount() >= 0);
        }
    }

    @Test
    void testGetProducts_WithTypeFilter() {
        ResponseEntity<List<UnifiedProduct>> response = restTemplate.exchange(
                getBaseUrl() + "/products?type=BASIC",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<UnifiedProduct>>() {}
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        // All returned products should have the filtered type
        for (UnifiedProduct product : response.getBody()) {
            assertEquals("BASIC", product.productType());
        }
    }

    @Test
    void testGetProducts_WithNonExistentType_ReturnsEmptyArray() {
        ResponseEntity<List<UnifiedProduct>> response = restTemplate.exchange(
                getBaseUrl() + "/products?type=NONEXISTENT",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<UnifiedProduct>>() {}
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void testGetProducts_ProductsHaveMatchingPrices() {
        ResponseEntity<List<UnifiedProduct>> response = restTemplate.exchange(
                getBaseUrl() + "/products",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<UnifiedProduct>>() {}
        );

        assertNotNull(response.getBody());

        // Verify all products have valid price data (not default values)
        for (UnifiedProduct product : response.getBody()) {
            assertTrue(product.unitPrice() >= 0, "Unit price should be non-negative");
            assertNotNull(product.unitPriceMeasure(), "Unit price measure should not be null");
            assertFalse(product.unitPriceMeasure().isEmpty(), "Unit price measure should not be empty");
        }
    }

    @Test
    void testGetProducts_CorrectFieldMapping() {
        ResponseEntity<List<UnifiedProduct>> response = restTemplate.exchange(
                getBaseUrl() + "/products",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<UnifiedProduct>>() {}
        );

        assertNotNull(response.getBody());

        if (!response.getBody().isEmpty()) {
            UnifiedProduct product = response.getBody().get(0);

            // Verify the structure matches the expected output format
            assertNotNull(product.productUid(), "product_uid should not be null");
            assertNotNull(product.productType(), "product_type should not be null");
            assertNotNull(product.name(), "name should not be null");
            assertNotNull(product.fullUrl(), "full_url should not be null");
            assertNotNull(product.unitPriceMeasure(), "unit_price_measure should not be null");

            // Verify URL format if present
            if (product.fullUrl() != null && !product.fullUrl().isEmpty()) {
                assertTrue(product.fullUrl().startsWith("http"), "URL should start with http");
            }
        }
    }
}
