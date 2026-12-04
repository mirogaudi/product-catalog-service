package mirogaudi.productcatalog.testhelper;

import mirogaudi.productcatalog.domain.Category;
import mirogaudi.productcatalog.domain.Product;
import mirogaudi.productcatalog.dto.CategoryRequest;
import mirogaudi.productcatalog.dto.CategoryResponse;
import mirogaudi.productcatalog.dto.ProductRequest;
import mirogaudi.productcatalog.dto.ProductResponse;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Set;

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

    public static CategoryResponse categoryResponse(Long id,
                                                    String name,
                                                    Long parentId) {
        return new CategoryResponse(
            id,
            name,
            parentId
        );
    }

    public static Product product(Long id) {
        return Product.builder()
            .id(id)
            .build();
    }

    public static Product product(Long id,
                                  String name,
                                  BigDecimal price,
                                  Currency currency,
                                  BigDecimal originalPrice,
                                  Currency originalCurrency,
                                  List<Category> categories) {
        return Product.builder()
            .id(id)
            .name(name)
            .price(price)
            .currency(currency.getCurrencyCode())
            .originalPrice(originalPrice)
            .originalCurrency(originalCurrency.getCurrencyCode())
            .categories(categories)
            .build();
    }

    public static ProductRequest productRequest(String name,
                                                BigDecimal originalPrice,
                                                String originalCurrency,
                                                Set<Long> categoryIds) {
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

    public static ProductResponse productResponse(Long id,
                                                  String name,
                                                  BigDecimal price,
                                                  Currency currency,
                                                  BigDecimal originalPrice,
                                                  Currency originalCurrency,
                                                  List<CategoryResponse> categories) {
        return new ProductResponse(
            id,
            name,
            price,
            currency.getCurrencyCode(),
            originalPrice,
            originalCurrency.getCurrencyCode(),
            categories
        );
    }

}
