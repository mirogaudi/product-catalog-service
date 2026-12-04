package mirogaudi.productcatalog.dto;

import mirogaudi.productcatalog.testhelper.Currencies;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

import static java.math.BigDecimal.ONE;
import static java.math.BigDecimal.ZERO;
import static mirogaudi.productcatalog.testhelper.TestDataFactory.productRequest;
import static mirogaudi.productcatalog.testhelper.ValidationTestHelper.assertPropertyInvalid;
import static mirogaudi.productcatalog.testhelper.ValidationTestHelper.assertPropertyValid;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductRequestTest {

    private static final String USD = Currencies.USD.getCurrencyCode();

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    void productRequest_null_or_blank_name(String name) {
        ProductRequest request = productRequest(name, ONE, USD, Set.of(1L));

        assertPropertyInvalid(request, "name");
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 257})
    void productRequest_invalid_name_length(int length) {
        String name = "a".repeat(length);
        ProductRequest request = productRequest(name, ONE, USD, Set.of(1L));

        assertPropertyInvalid(request, "name");
    }

    @ParameterizedTest
    @ValueSource(ints = {3, 256})
    void productRequest_valid_name_length(int length) {
        String name = "a".repeat(length);
        ProductRequest request = productRequest(name, ONE, USD, Set.of(1L));

        assertPropertyValid(request, "name");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"-0.01"})
    void productRequest_null_or_negative_originalPrice(BigDecimal originalPrice) {
        ProductRequest request = productRequest("product", originalPrice, USD, Set.of(1L));

        assertPropertyInvalid(request, "originalPrice");
    }

    @Test
    void productRequest_can_have_zero_originalPrice() {
        ProductRequest request = productRequest("product", ZERO, USD, Set.of(1L));

        assertPropertyValid(request, "originalPrice");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    void productRequest_null_or_blank_originalCurrency(String originalCurrency) {
        ProductRequest request = productRequest("product", ONE, originalCurrency, Set.of(1L));

        assertPropertyInvalid(request, "originalCurrency");
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 4})
    void productRequest_invalid_originalCurrency_length(int length) {
        String originalCurrency = "a".repeat(length);
        ProductRequest request = productRequest("product", ONE, originalCurrency, Set.of(1L));

        assertPropertyInvalid(request, "originalCurrency");
    }

    @ParameterizedTest
    @ValueSource(ints = {3})
    void productRequest_valid_originalCurrency_length(int length) {
        String originalCurrency = "a".repeat(length);
        ProductRequest request = productRequest("product", ONE, originalCurrency, Set.of(1L));

        assertPropertyValid(request, "originalCurrency");
    }

    @Test
    void productRequest_null_categoryIds() {
        ProductRequest request = productRequest("product", ONE, "USD", null);

        assertPropertyInvalid(request, "categoryIds");
    }

    @Test
    void productRequest_invalid_empty_categoryIds() {
        ProductRequest request = new ProductRequest("product", ONE, "USD", Set.of());

        assertPropertyInvalid(request, "categoryIds");
    }

    @Test
    void productRequest_copies_categoryIds_on_construction() {
        Set<Long> categoryIds = new HashSet<>(Set.of(1L));
        ProductRequest request = productRequest("product", ONE, USD, categoryIds);

        categoryIds.add(2L);

        assertEquals(Set.of(1L), request.categoryIds());
    }

    @Test
    void productRequest_categoryIds_are_immutable() {
        ProductRequest request = productRequest("product", ONE, USD, Set.of(1L));

        Set<Long> categoryIds = request.categoryIds();
        assertThrows(UnsupportedOperationException.class,
            () -> categoryIds.add(2L));

        assertEquals(Set.of(1L), categoryIds);
    }

}
