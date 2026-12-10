package mirogaudi.productcatalog.controller;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mirogaudi.productcatalog.dto.CategoryRequest;
import mirogaudi.productcatalog.dto.CategoryResponse;
import mirogaudi.productcatalog.service.CategoryService;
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
 * Rest controller for CRUD operations with a category.
 */
@RestController
@RequestMapping("/api/v1/categories")
@Tag(name = "Categories")
@Validated
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public List<CategoryResponse> getCategories() {
        return categoryService.findAll();
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<CategoryResponse> getCategory(
        @Parameter(description = "Category ID")
        @PathVariable Long id
    ) {
        return categoryService.find(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Category details to create",
            required = true,
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = CategoryRequest.class)
            )
        )
        @Valid @RequestBody CategoryRequest categoryRequest
    ) {
        CategoryResponse categoryResponse = categoryService.create(categoryRequest);

        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(categoryResponse.id())
            .toUri();

        return ResponseEntity.created(location).body(categoryResponse);
    }

    @PutMapping(value = "/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(
        @Parameter(description = "Category ID")
        @PathVariable Long id,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Category details to update",
            required = true,
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = CategoryRequest.class)
            )
        )
        @Valid @RequestBody CategoryRequest categoryRequest
    ) {
        CategoryResponse categoryResponse = categoryService.update(id, categoryRequest);

        return ResponseEntity.ok(categoryResponse);
    }

    @DeleteMapping(value = "/{id}")
    public ResponseEntity<Void> deleteCategory(
        @Parameter(description = "Category ID")
        @PathVariable Long id
    ) {
        categoryService.delete(id);

        return ResponseEntity.ok().build();
    }

}
