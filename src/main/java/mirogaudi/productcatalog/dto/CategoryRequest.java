package mirogaudi.productcatalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
    @NotBlank @Size(min = 3, max = 128) String name,
    Long parentId
) {
}
