package mirogaudi.productcatalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import mirogaudi.productcatalog.util.currency.ValidCurrencyCode;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public record ProductRequest(
    @NotBlank @Size(min = 3, max = 256) String name,
    @NotNull @PositiveOrZero BigDecimal originalPrice,
    @NotNull @ValidCurrencyCode String originalCurrency,
    @NotEmpty Set<@NotNull Long> categoryIds
) {
    public ProductRequest {
        categoryIds = categoryIds == null ? null : Collections.unmodifiableSet(new HashSet<>(categoryIds));
    }
}
