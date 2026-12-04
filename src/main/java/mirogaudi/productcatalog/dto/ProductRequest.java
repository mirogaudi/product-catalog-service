package mirogaudi.productcatalog.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.Set;

public record ProductRequest(
    @NotBlank @Size(min = 3, max = 256) String name,
    @NotNull @DecimalMin(value = "0.0") BigDecimal originalPrice,
    // TODO use Currency type
    @NotBlank @Size(min = 3, max = 3) String originalCurrency,
    @NotEmpty Set<Long> categoryIds
) {
    public ProductRequest {
        categoryIds = categoryIds == null ? Set.of() : Set.copyOf(categoryIds);
    }
}
