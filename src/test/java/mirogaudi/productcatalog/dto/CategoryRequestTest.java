package mirogaudi.productcatalog.dto;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CategoryRequestTest {

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    void categoryRequest_null_or_blank_name(String name) {
        CategoryRequest request = new CategoryRequest(name, null);

        try (ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory()) {
            assertTrue(validatorFactory.getValidator().validate(request).stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("name")));
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 129})
    void categoryRequest_invalid_name_length(int length) {
        CategoryRequest request = new CategoryRequest("a".repeat(length), null);

        try (ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory()) {
            assertTrue(validatorFactory.getValidator().validate(request).stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("name")));
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {3, 128})
    void categoryRequest_valid_name_length(int length) {
        CategoryRequest request = new CategoryRequest("a".repeat(length), null);

        try (ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory()) {
            assertTrue(validatorFactory.getValidator().validate(request).isEmpty());
        }
    }

    @Test
    void categoryRequest_shouldAllowMissingParentId() {
        CategoryRequest request = new CategoryRequest("category", null);

        try (ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory()) {
            assertTrue(validatorFactory.getValidator().validate(request).isEmpty());
        }
    }
}
