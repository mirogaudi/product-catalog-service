package mirogaudi.productcatalog.testhelper;

import mirogaudi.productcatalog.domain.Category;
import mirogaudi.productcatalog.domain.Product;
import mirogaudi.productcatalog.dto.CategoryRequest;
import mirogaudi.productcatalog.dto.CategoryResponse;
import mirogaudi.productcatalog.dto.ProductRequest;
import mirogaudi.productcatalog.dto.ProductResponse;

import java.math.BigDecimal;
import java.util.List;

import static java.math.BigDecimal.TWO;
import static mirogaudi.productcatalog.testhelper.Currencies.EUR;
import static mirogaudi.productcatalog.testhelper.Currencies.USD;

public class TestDataFactory {

    public static Category category(Long id) {
        return Category.builder()
            .id(id)
            .build();
    }

    public static Category category(Long id,
                                    String name,
                                    Category parent) {
        return Category.builder()
            .id(id)
            .name(name)
            .parent(parent)
            .build();
    }

    public static CategoryRequest categoryRequest(String name,
                                                  Long parentId) {
        return new CategoryRequest(
            name,
            parentId
        );
    }

    public static CategoryResponse categoryResponse(Category category) {
        return new CategoryResponse(
            category.getId(),
            category.getName(),
            category.getParentId()
        );
    }

    public static Product product(Long id) {
        return Product.builder()
            .id(id)
            .build();
    }

    public static Product product(Long id,
                                  String name,
                                  Category... categories) {
        return Product.builder()
            .id(id)
            .name(name)
            .price(BigDecimal.ONE)
            .currency(EUR.getCurrencyCode())
            .originalPrice(TWO)
            .originalCurrency(USD.getCurrencyCode())
            .categories(List.of(categories))
            .build();
    }

    public static ProductRequest productRequest(String name,
                                                BigDecimal originalPrice,
                                                String originalCurrency,
                                                List<Long> categoryIds) {
        return new ProductRequest(
            name,
            originalPrice,
            originalCurrency,
            categoryIds);
    }

    public static ProductResponse productResponse(Product product) {
        return new ProductResponse(
            product.getId(),
            product.getName(),
            product.getPrice(),
            product.getCurrency(),
            product.getOriginalPrice(),
            product.getOriginalCurrency(),
            product.getCategories().stream()
                .map(category -> new CategoryResponse(
                    category.getId(),
                    category.getName(),
                    category.getParentId()
                )).toList()
        );
    }

}
