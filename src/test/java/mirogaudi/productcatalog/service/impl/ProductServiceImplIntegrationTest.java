package mirogaudi.productcatalog.service.impl;

import jakarta.validation.ConstraintViolationException;
import mirogaudi.productcatalog.ProductCatalogServiceApplication;
import mirogaudi.productcatalog.dto.ProductRequest;
import mirogaudi.productcatalog.service.ProductService;
import mirogaudi.productcatalog.testhelper.Currencies;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;

import static java.math.BigDecimal.ONE;
import static mirogaudi.productcatalog.testhelper.TestDataFactory.productRequest;
import static mirogaudi.productcatalog.testhelper.ValidationTestHelper.assertConstraintViolationForProperty;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(classes = {ProductCatalogServiceApplication.class})
@ActiveProfiles("test")
class ProductServiceImplIntegrationTest {

    private static final String DB_NAME = "pcs-test-product-service-" + System.currentTimeMillis();
    private static final String USD = Currencies.USD.getCurrencyCode();

    @Autowired
    private ProductService productService;

    @DynamicPropertySource
    static void configureDataSource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> "jdbc:h2:mem:" + DB_NAME);
    }

    @ParameterizedTest
    @MethodSource("invalidProductRequests")
    void create_validates_ProductRequest(String property, ProductRequest productRequest) {
        ConstraintViolationException exception = assertThrows(ConstraintViolationException.class,
            () -> productService.create(productRequest));

        assertConstraintViolationForProperty(exception, property);
    }

    @ParameterizedTest
    @MethodSource("invalidProductRequests")
    void update_validates_ProductRequest(String property, ProductRequest productRequest) {
        ConstraintViolationException exception = assertThrows(ConstraintViolationException.class,
            () -> productService.update(1L, productRequest));

        assertConstraintViolationForProperty(exception, property);
    }

    private static Stream<Arguments> invalidProductRequests() {
        return Stream.of(
            Arguments.of("name", productRequest(null, ONE, USD, Set.of(1L))),
            Arguments.of("name", productRequest("", ONE, USD, Set.of(1L))),
            Arguments.of("name", productRequest(" ", ONE, USD, Set.of(1L))),
            Arguments.of("name", productRequest("a".repeat(2), ONE, USD, Set.of(1L))),
            Arguments.of("name", productRequest("a".repeat(257), ONE, USD, Set.of(1L))),

            Arguments.of("originalPrice", productRequest("product", null, USD, Set.of(1L))),
            Arguments.of("originalPrice", productRequest("product", ONE.negate(), USD, Set.of(1L))),

            Arguments.of("originalCurrency", productRequest("product", ONE, null, Set.of(1L))),
            Arguments.of("originalCurrency", productRequest("product", ONE, "", Set.of(1L))),
            Arguments.of("originalCurrency", productRequest("product", ONE, " ", Set.of(1L))),
            Arguments.of("originalCurrency", productRequest("product", ONE, "123", Set.of(1L))),
            Arguments.of("originalCurrency", productRequest("product", ONE, "usd", Set.of(1L))),
            Arguments.of("originalCurrency", productRequest("product", ONE, "US", Set.of(1L))),
            Arguments.of("originalCurrency", productRequest("product", ONE, "USDD", Set.of(1L))),
            Arguments.of("originalCurrency", productRequest("product", ONE, "ZZZ", Set.of(1L))),

            Arguments.of("categoryIds", productRequest("product", ONE, USD, null)),
            Arguments.of("categoryIds", productRequest("product", ONE, USD, Set.of())),
            Arguments.of("categoryIds[].<iterable element>",
                productRequest("product", ONE, USD, new HashSet<>(Arrays.asList(null, 1L))))
        );
    }

}
