package mirogaudi.productcatalog.service.impl;

import mirogaudi.productcatalog.domain.Category;
import mirogaudi.productcatalog.domain.Product;
import mirogaudi.productcatalog.dto.ProductRequest;
import mirogaudi.productcatalog.dto.ProductResponse;
import mirogaudi.productcatalog.mapper.ProductMapper;
import mirogaudi.productcatalog.repository.ProductRepository;
import mirogaudi.productcatalog.service.CategoryService;
import mirogaudi.productcatalog.service.CurrencyExchangeService;
import mirogaudi.productcatalog.testhelper.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import static mirogaudi.productcatalog.testhelper.Currencies.EUR;
import static mirogaudi.productcatalog.testhelper.Currencies.USD;
import static mirogaudi.productcatalog.testhelper.Currencies.getCurrency;
import static mirogaudi.productcatalog.testhelper.TestDataFactory.category;
import static mirogaudi.productcatalog.testhelper.TestDataFactory.product;
import static mirogaudi.productcatalog.testhelper.TestDataFactory.productRequest;
import static mirogaudi.productcatalog.testhelper.TestDataFactory.productResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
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
        verify(productMapper, times(2)).mapToProductResponse(any(Product.class));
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
        Set<Long> categoryIds = Set.of(1L, 2L);
        ProductRequest productRequest = productRequest("product", new BigDecimal("2.00"), USD.getCurrencyCode(), categoryIds);

        Currency originalCurrency = getCurrency(productRequest.originalCurrency());

        Currency currency = EUR;
        when(baseCurrency.get()).thenReturn(currency);

        BigDecimal price = new BigDecimal("1.00");
        when(currencyExchangeService.convert(
            productRequest.originalPrice(),
            originalCurrency,
            currency
        )).thenReturn(price);

        List<Category> categories = productRequest.categoryIds().stream().map(TestDataFactory::category).toList();
        when(categoryService.findAllById(categoryIds)).thenReturn(categories);

        Product expectedProduct = product(
            2L,
            productRequest.name(),
            price,
            currency,
            productRequest.originalPrice(),
            originalCurrency,
            categories
        );
        when(productRepository.save(any(Product.class))).thenReturn(expectedProduct);

        ProductResponse expectedProductResponse = productResponse(expectedProduct);
        when(productMapper.mapToProductResponse(expectedProduct)).thenReturn(expectedProductResponse);

        ProductResponse createdProductResponse = sut.create(productRequest);
        assertEquals(expectedProductResponse, createdProductResponse);

        verify(baseCurrency).get();
        verify(currencyExchangeService).convert(productRequest.originalPrice(), originalCurrency, currency);
        verify(categoryService).findAllById(categoryIds);
        verify(productRepository).save(any(Product.class));
        verify(productMapper).mapToProductResponse(expectedProduct);
    }

    @ParameterizedTest
    @ValueSource(strings = {"BHD", "XXX"})
    void create_rejectsOriginalCurrencyWithUnsupportedFractionDigits(String originalCurrencyCode) {
        ProductRequest productRequest = productRequest("product", new BigDecimal("2.00"), originalCurrencyCode, Set.of(1L));

        assertThrows(IllegalArgumentException.class,
            () -> sut.create(productRequest));

        verify(baseCurrency, never()).get();
        verify(currencyExchangeService, never()).convert(any(), any(), any());
        verify(categoryService, never()).findAllById(anySet());
        verify(productRepository, never()).save(any(Product.class));
    }

    @ParameterizedTest
    @CsvSource({
        "1.001, USD",
        "1.01, JPY"
    })
    void create_rejectsOriginalPriceWithExcessPrecision(String originalPrice,
                                                        String originalCurrencyCode) {
        ProductRequest productRequest = productRequest("product", new BigDecimal(originalPrice), originalCurrencyCode, Set.of(1L));

        assertThrows(IllegalArgumentException.class,
            () -> sut.create(productRequest));

        verify(baseCurrency, never()).get();
        verify(currencyExchangeService, never()).convert(any(), any(), any());
        verify(categoryService, never()).findAllById(anySet());
        verify(productRepository, never()).save(any(Product.class));
    }

    @ParameterizedTest
    @CsvSource({
        "USD, 2, 2.00",
        "USD, 2.0, 2.00",
        "USD, 2.00, 2.00",
        "USD, 2.000, 2.00"
    })
    void create_normalizesOriginalPriceToCurrencyScale(String originalCurrency,
                                                       String originalPrice,
                                                       String normalizedOriginalPrice) {
        Set<Long> categoryIds = Set.of(1L);
        ProductRequest productRequest = productRequest("product", new BigDecimal(originalPrice), originalCurrency, categoryIds);
        BigDecimal normalizedPrice = new BigDecimal(normalizedOriginalPrice);

        when(baseCurrency.get()).thenReturn(EUR);
        when(currencyExchangeService.convert(normalizedPrice, USD, EUR)).thenReturn(new BigDecimal("1.00"));
        when(categoryService.findAllById(categoryIds)).thenReturn(List.of(category(1L)));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        sut.create(productRequest);

        verify(currencyExchangeService).convert(normalizedPrice, USD, EUR);
        ArgumentCaptor<Product> savedProduct = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(savedProduct.capture());
        assertEquals(normalizedPrice, savedProduct.getValue().getOriginalPrice());
    }

    @ParameterizedTest
    @ValueSource(strings = {"BHD", "XXX"})
    void create_rejectsBaseCurrencyWithUnsupportedFractionDigits(String baseCurrencyCode) {
        ProductRequest productRequest = productRequest("product", new BigDecimal("2.00"), USD.getCurrencyCode(), Set.of(1L));
        when(baseCurrency.get()).thenReturn(getCurrency(baseCurrencyCode));

        assertThrows(IllegalStateException.class,
            () -> sut.create(productRequest));

        verify(baseCurrency).get();
        verify(currencyExchangeService, never()).convert(any(), any(), any());
        verify(categoryService, never()).findAllById(anySet());
        verify(productRepository, never()).save(any(Product.class));
    }

    @ParameterizedTest
    @NullSource
    void create_null_productRequest(ProductRequest productRequest) {
        assertThrows(IllegalArgumentException.class,
            () -> sut.create(productRequest));
    }

    @Test
    void create_null_converted_price() {
        Set<Long> categoryIds = Set.of(1L, 2L);
        ProductRequest productRequest = productRequest("product", new BigDecimal("2.00"), USD.getCurrencyCode(), categoryIds);

        Currency currency = EUR;
        when(baseCurrency.get()).thenReturn(currency);

        when(currencyExchangeService.convert(
            productRequest.originalPrice(),
            getCurrency(productRequest.originalCurrency()),
            currency
        )).thenReturn(null);

        assertThrows(IllegalStateException.class,
            () -> sut.create(productRequest));

        verify(categoryService, never()).findAllById(anySet());
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void create_nonexistent_categoryIds() {
        Set<Long> categoryIds = Set.of(1L, 2L, 3L, 4L);
        ProductRequest productRequest = productRequest("product", new BigDecimal("2.00"), USD.getCurrencyCode(), categoryIds);

        when(baseCurrency.get()).thenReturn(EUR);
        when(currencyExchangeService.convert(any(BigDecimal.class), any(Currency.class), any(Currency.class)))
            .thenReturn(new BigDecimal("1.00"));

        when(categoryService.findAllById(categoryIds)).thenReturn(List.of(category(2L), category(4L)));

        IllegalStateException e = assertThrows(IllegalStateException.class,
            () -> sut.create(productRequest));
        assertEquals("Not all categories were found. Expected: [1, 2, 3, 4], found: [2, 4]", e.getMessage());

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void update() {
        Long id = 2L;
        Set<Long> categoryIds = Set.of(1L, 2L);
        ProductRequest productRequest = productRequest("name", new BigDecimal("2.00"), USD.getCurrencyCode(), categoryIds);

        Product product = product(id);
        when(productRepository.findByIdWithCategories(id)).thenReturn(Optional.of(product));

        Currency originalCurrency = getCurrency(productRequest.originalCurrency());

        Currency currency = EUR;
        when(baseCurrency.get()).thenReturn(currency);

        BigDecimal price = new BigDecimal("1.00");
        when(currencyExchangeService.convert(
            productRequest.originalPrice(),
            originalCurrency,
            currency
        )).thenReturn(price);

        List<Category> categories = productRequest.categoryIds().stream().map(TestDataFactory::category).toList();
        when(categoryService.findAllById(categoryIds)).thenReturn(categories);

        Product expectedProduct = product(
            2L,
            productRequest.name(),
            price,
            currency,
            productRequest.originalPrice(),
            originalCurrency,
            categories
        );
        when(productRepository.save(any(Product.class))).thenReturn(expectedProduct);

        ProductResponse expectedProductResponse = productResponse(expectedProduct);
        when(productMapper.mapToProductResponse(expectedProduct)).thenReturn(expectedProductResponse);

        ProductResponse createdProductResponse = sut.update(id, productRequest);
        assertEquals(expectedProductResponse, createdProductResponse);

        verify(productRepository).findByIdWithCategories(id);
        verify(baseCurrency).get();
        verify(currencyExchangeService).convert(productRequest.originalPrice(), originalCurrency, currency);
        verify(categoryService).findAllById(categoryIds);
        verify(productRepository).save(any(Product.class));
        verify(productMapper).mapToProductResponse(expectedProduct);
    }

    @ParameterizedTest
    @NullSource
    void update_null_id(Long id) {
        ProductRequest productRequest = mock(ProductRequest.class);

        assertThrows(IllegalArgumentException.class,
            () -> sut.update(id, productRequest));
    }

    @ParameterizedTest
    @NullSource
    void update_null_productRequest(ProductRequest productRequest) {
        assertThrows(IllegalArgumentException.class,
            () -> sut.update(1L, productRequest));
    }

    @Test
    void update_invalid_id() {
        Long id = 1L;
        ProductRequest productRequest = mock(ProductRequest.class);

        when(productRepository.findByIdWithCategories(id)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class,
            () -> sut.update(id, productRequest));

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
