package mirogaudi.productcatalog.service.impl;

import jakarta.validation.ConstraintViolationException;
import mirogaudi.productcatalog.ProductCatalogServiceApplication;
import mirogaudi.productcatalog.dto.CategoryRequest;
import mirogaudi.productcatalog.service.CategoryService;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static mirogaudi.productcatalog.testhelper.TestDataFactory.categoryRequest;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
    @NullSource
    @ValueSource(strings = {"", " ", "ab"})
    void create_validates_CategoryRequest(String name) {
        CategoryRequest categoryRequest = categoryRequest(name, null);

        ConstraintViolationException exception = assertThrows(ConstraintViolationException.class,
            () -> categoryService.create(categoryRequest));

        assertTrue(exception.getConstraintViolations().stream()
            .anyMatch(violation -> violation.getPropertyPath().toString().endsWith("name")));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "ab"})
    void update_validates_CategoryRequest(String name) {
        CategoryRequest categoryRequest = categoryRequest(name, null);

        ConstraintViolationException exception = assertThrows(ConstraintViolationException.class,
            () -> categoryService.update(1L, categoryRequest));

        assertTrue(exception.getConstraintViolations().stream()
            .anyMatch(violation -> violation.getPropertyPath().toString().endsWith("name")));
    }

}
