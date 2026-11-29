package mirogaudi.productcatalog.service.impl;

import mirogaudi.productcatalog.domain.Product;
import mirogaudi.productcatalog.dto.ProductResponse;
import mirogaudi.productcatalog.mapper.ProductMapper;
import mirogaudi.productcatalog.repository.ProductRepository;
import mirogaudi.productcatalog.service.CategoryService;
import mirogaudi.productcatalog.service.CurrencyExchangeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import static java.math.BigDecimal.ONE;
import static java.math.BigDecimal.TEN;
import static mirogaudi.productcatalog.testhelper.Currencies.EUR;
import static mirogaudi.productcatalog.testhelper.Currencies.USD;
import static mirogaudi.productcatalog.testhelper.TestDataFactory.category;
import static mirogaudi.productcatalog.testhelper.TestDataFactory.product;
import static mirogaudi.productcatalog.testhelper.TestDataFactory.productResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private ProductMapper productMapper;
    @Mock
    private CategoryService categoryService;
    @Mock
    private Supplier<Currency> baseCurrency;
    @Mock
    private CurrencyExchangeService currencyExchangeService;

    @InjectMocks
    private ProductServiceImpl sut;

    @Test
    void findAll() {
        Product product1 = product(1L);
        Product product2 = product(2L);

        ProductResponse productResponse1 = productResponse(product1);
        ProductResponse productResponse2 = productResponse(product2);

        when(productRepository.findAllWithCategories()).thenReturn(List.of(product1, product2));
        when(productMapper.mapToProductResponse(product1)).thenReturn(productResponse1);
        when(productMapper.mapToProductResponse(product2)).thenReturn(productResponse2);

        List<ProductResponse> responses = sut.findAll();

        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals(List.of(productResponse1, productResponse2), responses);

        verify(productRepository).findAllWithCategories();
        verify(productMapper).mapToProductResponse(product1);
        verify(productMapper).mapToProductResponse(product2);
    }

    @Test
    void find() {
        Long id = 1L;
        Product product = product(id);
        ProductResponse productResponse = productResponse(product);

        when(productRepository.findByIdWithCategories(id)).thenReturn(Optional.of(product));
        when(productMapper.mapToProductResponse(product)).thenReturn(productResponse);

        Optional<ProductResponse> productResponseOptional = sut.find(id);
        assertTrue(productResponseOptional.isPresent());
        assertEquals(productResponse, productResponseOptional.get());

        verify(productRepository).findByIdWithCategories(id);
        verify(productMapper).mapToProductResponse(product);
    }

    @Test
    void find_not_found() {
        Long id = 1L;
        when(productRepository.findByIdWithCategories(id)).thenReturn(Optional.empty());

        assertTrue(sut.find(id).isEmpty());

        verify(productRepository).findByIdWithCategories(id);
        verify(productMapper, never()).mapToProductResponse(any(Product.class));
    }

    @ParameterizedTest
    @NullSource
    void find_null_id(Long id) {
        assertThrows(IllegalArgumentException.class,
            () -> sut.find(id));
    }

    @Test
    void create() {
        when(baseCurrency.get()).thenReturn(EUR);

        Long categoryId = 2L;
        Set<Long> categoryIds = Set.of(categoryId);
        when(categoryService.findAllById(categoryIds)).thenReturn(List.of(category(categoryId)));

        BigDecimal originalPrice = TEN;
        when(currencyExchangeService.convert(originalPrice, USD, EUR)).thenReturn(ONE);

        Product expectedProduct = product(1L, "name", category(categoryId));
        ProductResponse expectedResponse = productResponse(expectedProduct);
        when(productRepository.save(any(Product.class))).thenReturn(expectedProduct);
        when(productMapper.mapToProductResponse(expectedProduct)).thenReturn(expectedResponse);

        ProductResponse createdProduct = sut.create("name", originalPrice, USD, categoryIds);
        assertEquals(expectedResponse, createdProduct);

        verify(currencyExchangeService).convert(originalPrice, USD, EUR);
        verify(productRepository).save(any(Product.class));
        verify(productMapper).mapToProductResponse(expectedProduct);
    }

    @Test
    void create_null_converted_price() {
        when(baseCurrency.get()).thenReturn(EUR);

        Long categoryId = 2L;
        Set<Long> categoryIds = Set.of(categoryId);
        when(categoryService.findAllById(categoryIds)).thenReturn(List.of(category(categoryId)));

        BigDecimal originalPrice = TEN;
        when(currencyExchangeService.convert(originalPrice, USD, EUR)).thenReturn(null);

        assertThrows(IllegalStateException.class,
            () -> sut.create("name", originalPrice, USD, categoryIds));

        verify(productRepository, never()).save(any(Product.class));
    }

    @ParameterizedTest
    @NullSource
    void create_null_name(String name) {
        Set<Long> categoryIds = Set.of(1L);

        assertThrows(IllegalArgumentException.class,
            () -> sut.create(name, TEN, USD, categoryIds));
    }

    @ParameterizedTest
    @NullSource
    void create_null_originalPrice(BigDecimal originalPrice) {
        Set<Long> categoryIds = Set.of(1L);

        assertThrows(IllegalArgumentException.class,
            () -> sut.create("name", originalPrice, USD, categoryIds));
    }

    @ParameterizedTest
    @ValueSource(longs = {-1, 0})
    void create_negative_or_zero_originalPrice(long value) {
        BigDecimal originalPrice = BigDecimal.valueOf(value);

        Set<Long> categoryIds = Set.of(1L);

        assertThrows(IllegalArgumentException.class,
            () -> sut.create("name", originalPrice, USD, categoryIds));
    }

    @ParameterizedTest
    @NullSource
    void create_null_originalCurrency(Currency originalCurrency) {
        Set<Long> categoryIds = Set.of(1L);

        assertThrows(IllegalArgumentException.class,
            () -> sut.create("name", TEN, originalCurrency, categoryIds));
    }

    @ParameterizedTest
    @NullSource
    void create_null_categoryIds(Set<Long> categoryIds) {
        assertThrows(IllegalArgumentException.class,
            () -> sut.create("name", TEN, USD, categoryIds));
    }

    @ParameterizedTest
    @EmptySource
    void create_empty_categoryIds(Set<Long> categoryIds) {
        assertThrows(IllegalArgumentException.class,
            () -> sut.create("name", TEN, USD, categoryIds));
    }

    @Test
    void create_nonexistent_categoryIds() {
        Set<Long> categoryIds = Set.of(1L, 2L, 3L, 4L);
        when(categoryService.findAllById(categoryIds)).thenReturn(List.of(category(2L), category(4L)));

        IllegalStateException e = assertThrows(IllegalStateException.class,
            () -> sut.create("name", ONE, EUR, categoryIds));
        assertEquals("Not all categories were found. Expected: [1, 2, 3, 4], found: [2, 4]", e.getMessage());

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void update() {
        when(baseCurrency.get()).thenReturn(EUR);

        Long id = 1L;
        Product product = product(id);
        when(productRepository.findByIdWithCategories(id)).thenReturn(Optional.of(product));

        Long categoryId = 2L;
        Set<Long> categoryIds = Set.of(categoryId);
        when(categoryService.findAllById(categoryIds)).thenReturn(List.of(category(categoryId)));

        BigDecimal originalPrice = TEN;
        when(currencyExchangeService.convert(originalPrice, EUR, EUR)).thenReturn(TEN);

        Product expectedProduct = product(id, "name", category(categoryId));
        ProductResponse expectedResponse = productResponse(expectedProduct);
        when(productRepository.save(any(Product.class))).thenReturn(expectedProduct);
        when(productMapper.mapToProductResponse(expectedProduct)).thenReturn(expectedResponse);

        ProductResponse updatedProduct = sut.update(id, "name", originalPrice, EUR, categoryIds);
        assertEquals(expectedResponse, updatedProduct);

        verify(currencyExchangeService).convert(originalPrice, EUR, EUR);
        verify(productRepository).save(any(Product.class));
        verify(productMapper).mapToProductResponse(expectedProduct);
    }

    @Test
    void update_null_converted_price() {
        when(baseCurrency.get()).thenReturn(EUR);

        Long id = 1L;
        Product product = product(id);
        when(productRepository.findByIdWithCategories(id)).thenReturn(Optional.of(product));

        Long categoryId = 2L;
        Set<Long> categoryIds = Set.of(categoryId);
        when(categoryService.findAllById(categoryIds)).thenReturn(List.of(category(categoryId)));

        BigDecimal originalPrice = TEN;
        when(currencyExchangeService.convert(originalPrice, USD, EUR)).thenReturn(null);

        assertThrows(IllegalStateException.class,
            () -> sut.update(id, "name", originalPrice, USD, categoryIds));

        verify(productRepository, never()).save(any(Product.class));
    }

    @ParameterizedTest
    @NullSource
    void update_null_id(Long id) {
        Set<Long> categoryIds = Set.of(1L);

        assertThrows(IllegalArgumentException.class,
            () -> sut.update(id, "name", TEN, USD, categoryIds));
    }

    @Test
    void update_invalid_id() {
        Long id = 1L;
        when(productRepository.findByIdWithCategories(id)).thenReturn(Optional.empty());

        Set<Long> categoryIds = Set.of(1L);

        assertThrows(IllegalStateException.class,
            () -> sut.update(id, "name", ONE, EUR, categoryIds));

        verify(productRepository, never()).save(any(Product.class));
    }

    @ParameterizedTest
    @NullSource
    void update_null_name(String name) {
        Set<Long> categoryIds = Set.of(1L);

        assertThrows(IllegalArgumentException.class,
            () -> sut.update(1L, name, TEN, USD, categoryIds));
    }

    @ParameterizedTest
    @NullSource
    void update_null_originalPrice(BigDecimal originalPrice) {
        Set<Long> categoryIds = Set.of(1L);

        assertThrows(IllegalArgumentException.class,
            () -> sut.update(1L, "name", originalPrice, USD, categoryIds));
    }

    @ParameterizedTest
    @ValueSource(longs = {-1, 0})
    void update_negative_or_zero_originalPrice(long value) {
        BigDecimal originalPrice = BigDecimal.valueOf(value);

        Set<Long> categoryIds = Set.of(1L);

        assertThrows(IllegalArgumentException.class,
            () -> sut.update(1L, "name", originalPrice, USD, categoryIds));
    }

    @ParameterizedTest
    @NullSource
    void update_null_originalCurrency(Currency originalCurrency) {
        Set<Long> categoryIds = Set.of(1L);

        assertThrows(IllegalArgumentException.class,
            () -> sut.update(1L, "name", TEN, originalCurrency, categoryIds));
    }

    @ParameterizedTest
    @NullSource
    void update_null_categoryIds(Set<Long> categoryIds) {
        assertThrows(IllegalArgumentException.class,
            () -> sut.update(1L, "name", TEN, USD, categoryIds));
    }

    @Test
    void update_invalid_categoryIds() {
        Long id = 1L;
        Product product = product(id);
        when(productRepository.findByIdWithCategories(id)).thenReturn(Optional.of(product));

        Set<Long> categoryIds = Set.of(1L, 2L, 3L, 4L);
        when(categoryService.findAllById(categoryIds)).thenReturn(List.of(category(2L), category(4L)));

        IllegalStateException e = assertThrows(IllegalStateException.class,
            () -> sut.update(id, "name", ONE, EUR, categoryIds));

        assertEquals("Not all categories were found. Expected: [1, 2, 3, 4], found: [2, 4]", e.getMessage());

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void delete() {
        Long id = 1L;
        when(productRepository.existsById(id)).thenReturn(true);

        sut.delete(id);

        verify(productRepository).deleteById(id);
    }

    @ParameterizedTest
    @NullSource
    void delete_null_id(Long id) {
        assertThrows(IllegalArgumentException.class,
            () -> sut.delete(id));
    }

    @Test
    void delete_invalid_id() {
        Long id = 1L;
        when(productRepository.existsById(id)).thenReturn(false);

        assertThrows(IllegalStateException.class,
            () -> sut.delete(id));

        verify(productRepository, never()).save(any(Product.class));
    }

}
