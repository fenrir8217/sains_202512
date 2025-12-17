package uk.co.sainsburys.interview.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uk.co.sainsburys.interview.controller.response.UnifiedProduct;
import uk.co.sainsburys.interview.service.ProductService;

import java.util.List;

@RestController
public class ProductController {

    private final ProductService productService;

    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/products")
    public ResponseEntity<List<UnifiedProduct>> getProducts(
            @RequestParam(value = "type", required = false) String type) {
        List<UnifiedProduct> products = productService.getUnifiedProducts(type);
        return ResponseEntity.ok(products);
    }
}
