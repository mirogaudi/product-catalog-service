package mirogaudi.productcatalog.testhelper;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import lombok.NoArgsConstructor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@NoArgsConstructor
public final class ValidationTestHelper {

    public static void assertConstraintViolationForProperty(ConstraintViolationException exception, String property) {
        assertTrue(exception.getConstraintViolations().stream()
            .anyMatch(violation -> violation.getPropertyPath().toString().endsWith(property)));
    }

    public static void assertPropertyValid(Object object, String property) {
        assertPropertyValidity(object, property, true);
    }

    public static void assertPropertyInvalid(Object object, String property) {
        assertPropertyValidity(object, property, false);
    }

    private static void assertPropertyValidity(Object object, String property, boolean expectedValidity) {
        try (ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory()) {
            assertEquals(
                expectedValidity,
                validatorFactory.getValidator().validateProperty(object, property).isEmpty()
            );
        }
    }
}
