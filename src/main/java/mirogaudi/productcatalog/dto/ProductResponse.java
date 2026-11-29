package mirogaudi.productcatalog.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProductResponse(
    Long id,
    String name,
    BigDecimal price,
    String currency,
    BigDecimal originalPrice,
    String originalCurrency,
    List<CategoryResponse> categories
) {
    public ProductResponse {
        categories = categories == null ? List.of() : List.copyOf(categories);
    }
}
