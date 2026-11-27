package mirogaudi.productcatalog.mapper;

import mirogaudi.productcatalog.domain.Category;
import mirogaudi.productcatalog.domain.Product;
import mirogaudi.productcatalog.dto.CategoryResponse;
import mirogaudi.productcatalog.dto.ProductResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static mirogaudi.productcatalog.testhelper.Currencies.EUR;
import static mirogaudi.productcatalog.testhelper.Currencies.USD;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductMapperTest {

    @Mock
    private CategoryMapper categoryMapper;

    @InjectMocks
    private ProductMapper sut;

    @ParameterizedTest
    @NullSource
    void mapToProductResponse_null_product(Product product) {
        assertThrows(IllegalArgumentException.class,
            () -> sut.mapToProductResponse(product));
    }

    @Test
    void mapToProductResponse_mapsProductFieldsAndCategories() {
        Category parentCategory = Category.builder().id(1L).name("Computers").build();
        Category category1 = Category.builder().id(2L).name("Portable computers").parent(parentCategory).build();
        Category category2 = Category.builder().id(3L).name("Apple").build();

        Product product = Product.builder()
            .id(1L)
            .name("iPad")
            .price(BigDecimal.ONE)
            .currency(EUR.getCurrencyCode())
            .originalPrice(BigDecimal.TWO)
            .originalCurrency(USD.getCurrencyCode())
            .categories(List.of(category1, category2))
            .build();

        CategoryResponse categoryResponse1 = categoryResponse(category1);
        CategoryResponse categoryResponse2 = categoryResponse(category2);

        when(categoryMapper.mapToCategoryResponse(category1)).thenReturn(categoryResponse1);
        when(categoryMapper.mapToCategoryResponse(category2)).thenReturn(categoryResponse2);

        ProductResponse response = sut.mapToProductResponse(product);

        assertEquals(product.getId(), response.id());
        assertEquals(product.getName(), response.name());
        assertEquals(product.getPrice(), response.price());
        assertEquals(product.getCurrency(), response.currency());
        assertEquals(product.getOriginalPrice(), response.originalPrice());
        assertEquals(product.getOriginalCurrency(), response.originalCurrency());

        List<CategoryResponse> categoryResponses = response.categories();
        assertNotNull(categoryResponses);
        assertEquals(2, categoryResponses.size());
        assertEquals(List.of(categoryResponse1, categoryResponse2), categoryResponses);

        verify(categoryMapper, times(2)).mapToCategoryResponse(any(Category.class));
    }

    private static CategoryResponse categoryResponse(Category category) {
        return new CategoryResponse(
            category.getId(),
            category.getName(),
            category.getParentId()
        );
    }

}
