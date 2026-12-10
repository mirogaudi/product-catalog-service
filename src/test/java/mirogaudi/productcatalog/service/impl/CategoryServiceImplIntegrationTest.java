package mirogaudi.productcatalog.service.impl;

import jakarta.validation.ConstraintViolationException;
import mirogaudi.productcatalog.ProductCatalogServiceApplication;
import mirogaudi.productcatalog.dto.CategoryRequest;
import mirogaudi.productcatalog.service.CategoryService;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.util.stream.Stream;

import static mirogaudi.productcatalog.testhelper.TestDataFactory.categoryRequest;
import static mirogaudi.productcatalog.testhelper.ValidationTestHelper.assertConstraintViolationForProperty;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(classes = {ProductCatalogServiceApplication.class})
@ActiveProfiles("test")
class CategoryServiceImplIntegrationTest {

    private static final String DB_NAME = "pcs-test-category-service-" + System.currentTimeMillis();

    @Autowired
    private CategoryService categoryService;

    @DynamicPropertySource
    static void configureDataSource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> "jdbc:h2:mem:" + DB_NAME);
    }

    @ParameterizedTest
    @MethodSource("invalidCategoryRequests")
    void create_validates_CategoryRequest(String property, CategoryRequest categoryRequest) {
        ConstraintViolationException exception = assertThrows(ConstraintViolationException.class,
            () -> categoryService.create(categoryRequest));

        assertConstraintViolationForProperty(exception, property);
    }

    @ParameterizedTest
    @MethodSource("invalidCategoryRequests")
    void update_validates_CategoryRequest(String property, CategoryRequest categoryRequest) {
        ConstraintViolationException exception = assertThrows(ConstraintViolationException.class,
            () -> categoryService.update(1L, categoryRequest));

        assertConstraintViolationForProperty(exception, property);
    }

    private static Stream<Arguments> invalidCategoryRequests() {
        return Stream.of(
            Arguments.of("name", categoryRequest(null, null)),
            Arguments.of("name", categoryRequest("", null)),
            Arguments.of("name", categoryRequest(" ", null)),
            Arguments.of("name", categoryRequest("a".repeat(2), null)),
            Arguments.of("name", categoryRequest("a".repeat(129), null))
        );
    }

}
