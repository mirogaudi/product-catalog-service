package mirogaudi.productcatalog.domain;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductTest {

    @Test
    void testHashCode() {
        assertEquals(Product.class.hashCode(), new Product().hashCode());
    }

    @Test
    void product_should_have_categories() {
        Product product = Product.builder()
            .categories(List.of())
            .build();

        try (ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory()) {
            assertTrue(validatorFactory.getValidator().validate(product).stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("categories")));
        }
    }

    @Test
    void product_can_have_multiple_categories() {
        Category parentCategory = Category.builder().build();
        Category category1 = Category.builder().parent(parentCategory).build();
        Category category2 = Category.builder().parent(category1).build();

        Product product = Product.builder()
            .categories(List.of(parentCategory, category1, category2))
            .build();

        try (ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory()) {
            assertFalse(validatorFactory.getValidator().validate(product).stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("categories")));
        }
    }
}
