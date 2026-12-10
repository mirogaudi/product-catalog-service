package mirogaudi.productcatalog.controller;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mirogaudi.productcatalog.dto.ProductRequest;
import mirogaudi.productcatalog.dto.ProductResponse;
import mirogaudi.productcatalog.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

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
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Product details to create",
            required = true,
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ProductRequest.class)
            )
        )
        @Valid @RequestBody ProductRequest productRequest
    ) {
        ProductResponse productResponse = productService.create(productRequest);

        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(productResponse.id())
            .toUri();

        return ResponseEntity.created(location).body(productResponse);
    }

    @PutMapping(value = "/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
        @Parameter(description = "Product ID")
        @PathVariable Long id,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Product details to update",
            required = true,
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ProductRequest.class)
            )
        )
        @Valid @RequestBody ProductRequest productRequest
    ) {
        ProductResponse productResponse = productService.update(id, productRequest);

        return ResponseEntity.ok(productResponse);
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
