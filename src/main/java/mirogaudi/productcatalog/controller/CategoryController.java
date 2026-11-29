package mirogaudi.productcatalog.controller;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import mirogaudi.productcatalog.dto.CategoryResponse;
import mirogaudi.productcatalog.service.CategoryService;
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
        @Parameter(description = "Category name")
        @RequestParam @Size(min = 3, max = 128) String name,

        @Parameter(description = "Parent category ID")
        @RequestParam(required = false) Long parentId
    ) {
        CategoryResponse createdCategory = categoryService.create(name, parentId);

        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(createdCategory.id())
            .toUri();

        return ResponseEntity.created(location).body(createdCategory);
    }

    @PutMapping(value = "/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(
        @Parameter(description = "Category ID")
        @PathVariable Long id,

        @Parameter(description = "Category name")
        @RequestParam @Size(min = 3, max = 128) String name,

        @Parameter(description = "Parent category ID")
        @RequestParam(required = false) Long parentId
    ) {
        CategoryResponse updatedCategory = categoryService.update(id, name, parentId);

        return ResponseEntity.ok(updatedCategory);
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
