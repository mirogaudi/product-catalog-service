package mirogaudi.productcatalog.controller;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import mirogaudi.productcatalog.dto.ProductResponse;
import mirogaudi.productcatalog.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.Currency;
import java.util.List;
import java.util.Set;

/**
 * Rest controller for CRUD operations with a product.
 */
@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Products")
@Validated
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public List<ProductResponse> getProducts() {
        return productService.findAll();
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<ProductResponse> getProduct(
        @Parameter(description = "Product ID")
        @PathVariable Long id
    ) {
        return productService.find(id).map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
        @Parameter(description = "Product name")
        @RequestParam @Size(min = 3, max = 256) String name,

        @Parameter(description = "Product original price")
        @RequestParam BigDecimal originalPrice,

        @Parameter(description = "Product original currency ISO code",
            schema = @Schema(allowableValues = {"EUR", "USD", "CNY", "KRW", "JPY"}))
        @RequestParam String originalCurrency,

        @Parameter(description = "Product category ID")
        @RequestParam @NotEmpty Long... categoryId
    ) {
        ProductResponse createdProduct = productService.create(
            name,
            originalPrice, Currency.getInstance(originalCurrency),
            Set.of(categoryId)
        );

        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(createdProduct.id())
            .toUri();

        return ResponseEntity.created(location).body(createdProduct);
    }

    @PutMapping(value = "/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
        @Parameter(description = "Product ID")
        @PathVariable Long id,

        @Parameter(description = "Product name")
        @RequestParam @Size(min = 3, max = 256) String name,

        @Parameter(description = "Product original price")
        @RequestParam @Positive BigDecimal originalPrice,

        @Parameter(description = "Product original currency ISO code",
            schema = @Schema(allowableValues = {"EUR", "USD", "CNY", "KRW", "JPY"}))
        @RequestParam String originalCurrency,

        @Parameter(description = "Product category ID")
        @RequestParam @NotEmpty Long... categoryId
    ) {
        ProductResponse updatedProduct = productService.update(
            id, name,
            originalPrice, Currency.getInstance(originalCurrency),
            Set.of(categoryId)
        );

        return ResponseEntity.ok(updatedProduct);
    }

    @DeleteMapping(value = "/{id}")
    public ResponseEntity<Void> deleteProduct(
        @Parameter(description = "Product ID")
        @PathVariable Long id
    ) {
        productService.delete(id);

        return ResponseEntity.ok().build();
    }

}
