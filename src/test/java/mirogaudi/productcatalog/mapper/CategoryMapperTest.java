package mirogaudi.productcatalog.mapper;

import mirogaudi.productcatalog.domain.Category;
import mirogaudi.productcatalog.dto.CategoryResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CategoryMapperTest {

    private final CategoryMapper sut = new CategoryMapper();

    @ParameterizedTest
    @NullSource
    void mapToCategoryResponse_null_category(Category category) {
        assertThrows(IllegalArgumentException.class,
            () -> sut.mapToCategoryResponse(category));
    }

    @Test
    void mapToCategoryResponse_withoutParent() {
        Category category = category(1L, "Computers", null);

        CategoryResponse response = sut.mapToCategoryResponse(category);

        assertEquals(category.getId(), response.id());
        assertEquals(category.getName(), response.name());
        assertNull(response.parentId());
    }

    @Test
    void mapToCategoryResponse_withParent() {
        Category parent = category(1L, "Computers", null);
        Category category = category(2L, "Portable computers", parent);

        CategoryResponse response = sut.mapToCategoryResponse(category);

        assertEquals(category.getId(), response.id());
        assertEquals(category.getName(), response.name());
        assertEquals(parent.getId(), response.parentId());
    }

    private static Category category(Long id, String name, Category parent) {
        return Category.builder()
            .id(id)
            .name(name)
            .parent(parent)
            .build();
    }
}
