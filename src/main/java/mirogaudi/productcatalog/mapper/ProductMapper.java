package mirogaudi.productcatalog.mapper;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import mirogaudi.productcatalog.domain.Product;
import mirogaudi.productcatalog.dto.ProductResponse;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductMapper {

    private final CategoryMapper categoryMapper;

    public ProductResponse mapToProductResponse(@NonNull Product product) {
        return new ProductResponse(
            product.getId(),
            product.getName(),
            product.getPrice(),
            product.getCurrency(),
            product.getOriginalPrice(),
            product.getOriginalCurrency(),
            product.getCategories().stream()
                .map(categoryMapper::mapToCategoryResponse)
                .toList()
        );
    }
}
