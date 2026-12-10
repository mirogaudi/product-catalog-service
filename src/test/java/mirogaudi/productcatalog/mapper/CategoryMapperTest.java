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
    void mapToCategoryResponse_without_parent() {
        Category category = Category.builder()
            .id(1L)
            .name("Computers")
            .build();

        CategoryResponse response = sut.mapToCategoryResponse(category);

        assertEquals(category.getId(), response.id());
        assertEquals(category.getName(), response.name());
        assertNull(response.parentId());
    }

    @Test
    void mapToCategoryResponse_with_Parent() {
        Category parent = Category.builder()
            .id(1L)
            .name("Computers")
            .build();
        Category category = Category.builder()
            .id(2L)
            .name("Portable computers")
            .parent(parent)
            .build();

        CategoryResponse response = sut.mapToCategoryResponse(category);

        assertEquals(category.getId(), response.id());
        assertEquals(category.getName(), response.name());
        assertEquals(parent.getId(), response.parentId());
    }

}
