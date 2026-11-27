package mirogaudi.productcatalog.mapper;

import lombok.NonNull;
import mirogaudi.productcatalog.domain.Category;
import mirogaudi.productcatalog.dto.CategoryResponse;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {
    public CategoryResponse mapToCategoryResponse(@NonNull Category category) {
        return new CategoryResponse(
            category.getId(),
            category.getName(),
            (category.getParent() != null) ? category.getParent().getId() : null
        );
    }
}
