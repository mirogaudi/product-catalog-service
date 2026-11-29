package mirogaudi.productcatalog.dto;

import mirogaudi.productcatalog.testhelper.Currencies;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static mirogaudi.productcatalog.testhelper.TestDataFactory.productRequest;
import static mirogaudi.productcatalog.testhelper.ValidationTestHelper.assertPropertyInvalid;
import static mirogaudi.productcatalog.testhelper.ValidationTestHelper.assertPropertyValid;

class ProductRequestTest {

    private static final String USD = Currencies.USD.getCurrencyCode();

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    void productRequest_null_or_blank_name(String name) {
        ProductRequest request = productRequest(name, BigDecimal.ONE, USD, List.of(1L));

        assertPropertyInvalid(request, "name");
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 257})
    void productRequest_invalid_name_length(int length) {
        String name = "a".repeat(length);
        ProductRequest request = productRequest(name, BigDecimal.ONE, USD, List.of(1L));

        assertPropertyInvalid(request, "name");
    }

    @ParameterizedTest
    @ValueSource(ints = {3, 256})
    void productRequest_valid_name_length(int length) {
        String name = "a".repeat(length);
        ProductRequest request = productRequest(name, BigDecimal.ONE, USD, List.of(1L));

        assertPropertyValid(request, "name");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"-0.01"})
    void productRequest_null_or_negative_originalPrice(BigDecimal originalPrice) {
        ProductRequest request = productRequest("product", originalPrice, USD, List.of(1L));

        assertPropertyInvalid(request, "originalPrice");
    }

    @Test
    void productRequest_can_have_zero_originalPrice() {
        ProductRequest request = productRequest("product", BigDecimal.ZERO, USD, List.of(1L));

        assertPropertyValid(request, "originalPrice");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    void productRequest_null_or_blank_originalCurrency(String originalCurrency) {
        ProductRequest request = productRequest("product", BigDecimal.ONE, originalCurrency, List.of(1L));

        assertPropertyInvalid(request, "originalCurrency");
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 4})
    void productRequest_invalid_originalCurrency_length(int length) {
        String originalCurrency = "a".repeat(length);
        ProductRequest request = productRequest("product", BigDecimal.ONE, originalCurrency, List.of(1L));

        assertPropertyInvalid(request, "originalCurrency");
    }

    @ParameterizedTest
    @ValueSource(ints = {3})
    void productRequest_valid_originalCurrency_length(int length) {
        String originalCurrency = "a".repeat(length);
        ProductRequest request = productRequest("product", BigDecimal.ONE, originalCurrency, List.of(1L));

        assertPropertyValid(request, "originalCurrency");
    }

    @Test
    void productRequest_null_categoryIds() {
        ProductRequest request = productRequest("product", BigDecimal.ONE, "USD", null);

        assertPropertyInvalid(request, "categoryIds");
    }

    @Test
    void productRequest_invalid_empty_categoryIds() {
        ProductRequest request = new ProductRequest("product", BigDecimal.ONE, "USD", List.of());

        assertPropertyInvalid(request, "categoryIds");
    }

    @Test
    void productRequest_copies_categoryIds_on_construction() {
        List<Long> categoryIds = new ArrayList<>(List.of(1L));
        ProductRequest request = productRequest("product", BigDecimal.ONE, USD, categoryIds);

        categoryIds.add(2L);

        assertEquals(List.of(1L), request.categoryIds());
    }

    @Test
    void productRequest_returns_copy_of_categoryIds() {
        ProductRequest request = productRequest("product", BigDecimal.ONE, USD, new ArrayList<>(List.of(1L)));

        request.categoryIds().add(2L);

        assertEquals(List.of(1L), request.categoryIds());
    }

}
