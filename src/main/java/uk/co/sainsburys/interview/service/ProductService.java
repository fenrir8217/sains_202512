package uk.co.sainsburys.interview.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uk.co.sainsburys.interview.client.ProductsClient;
import uk.co.sainsburys.interview.client.model.Product;
import uk.co.sainsburys.interview.client.model.ProductPrice;
import uk.co.sainsburys.interview.controller.response.UnifiedProduct;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductsClient productsClient;

    @Autowired
    public ProductService(ProductsClient productsClient) {
        this.productsClient = productsClient;
    }

    public List<UnifiedProduct> getUnifiedProducts(String productType) {
        Set<Product> products = productsClient.getProducts();
        Set<ProductPrice> productPrices = productsClient.getProductsPrices();

        // Create a map of productUid to ProductPrice for efficient lookup
        Map<Integer, ProductPrice> priceMap = productPrices.stream()
                .collect(Collectors.toMap(ProductPrice::productUid, price -> price));

        // Merge products with their prices
        List<UnifiedProduct> unifiedProducts = products.stream()
                .filter(product -> priceMap.containsKey(product.productUid()))
                .map(product -> {
                    ProductPrice price = priceMap.get(product.productUid());
                    return new UnifiedProduct(
                            product.productUid(),
                            product.productType(),
                            product.name(),
                            product.fullUrl(),
                            price.unitPrice(),
                            price.unitPriceMeasure(),
                            price.unitPriceMeasureAmount()
                    );
                })
                .collect(Collectors.toList());

        // Apply filter if productType is provided
        if (productType != null && !productType.isEmpty()) {
            return unifiedProducts.stream()
                    .filter(product -> product.productType().equals(productType))
                    .collect(Collectors.toList());
        }

        return unifiedProducts;
    }
}
