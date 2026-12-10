package mirogaudi.productcatalog.service.impl;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import mirogaudi.productcatalog.domain.Category;
import mirogaudi.productcatalog.domain.Product;
import mirogaudi.productcatalog.dto.ProductRequest;
import mirogaudi.productcatalog.dto.ProductResponse;
import mirogaudi.productcatalog.mapper.ProductMapper;
import mirogaudi.productcatalog.repository.ProductRepository;
import mirogaudi.productcatalog.service.CategoryService;
import mirogaudi.productcatalog.service.CurrencyExchangeService;
import mirogaudi.productcatalog.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

@Service
@Validated
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    private final Supplier<Currency> baseCurrency;
    private final CurrencyExchangeService currencyExchangeService;

    private final CategoryService categoryService;

    @Override
    public List<ProductResponse> findAll() {
        return productRepository.findAllWithCategories().stream()
            .map(productMapper::mapToProductResponse)
            .toList();
    }

    @Override
    public Optional<ProductResponse> find(@NonNull Long id) {
        return productRepository.findByIdWithCategories(id)
            .map(productMapper::mapToProductResponse);
    }

    @Override
    @Transactional
    public ProductResponse create(@NonNull ProductRequest productRequest) {
        return productMapper.mapToProductResponse(
            save(new Product(), productRequest)
        );
    }

    @Override
    @Transactional
    public ProductResponse update(@NonNull Long id,
                                  @NonNull ProductRequest productRequest) {
        Optional<Product> productOptional = productRepository.findByIdWithCategories(id);

        Assert.state(productOptional.isPresent(),
            "Product with id '%d' not found"
                .formatted(id));

        return productMapper.mapToProductResponse(
            save(productOptional.get(), productRequest)
        );
    }

    private Product save(Product product,
                         ProductRequest productRequest) {
        // validate original currency
        Currency originalCurrency = Currency.getInstance(productRequest.originalCurrency());
        int originalCurrencyFractionDigits = originalCurrency.getDefaultFractionDigits();
        Assert.isTrue(List.of(0, 2).contains(originalCurrencyFractionDigits),
            "Original currency must have 0 or 2 fraction digits");

        // validate and normalize original price
        BigDecimal originalPrice = productRequest.originalPrice();
        Assert.isTrue(originalPrice.stripTrailingZeros().scale() <= originalCurrencyFractionDigits,
            "Original price must have at most %d fraction digits for original currency '%s'"
                .formatted(originalCurrencyFractionDigits, originalCurrency));
        originalPrice = originalPrice.setScale(originalCurrencyFractionDigits, RoundingMode.UNNECESSARY);

        // validate currency
        Currency currency = baseCurrency.get();
        Assert.state(List.of(0, 2).contains(currency.getDefaultFractionDigits()),
            "Base currency must have 0 or 2 fraction digits");

        // convert price
        BigDecimal price = currencyExchangeService.convert(originalPrice, originalCurrency, currency);
        Assert.state(price != null,
            "Failed to convert original price '%s' from '%s' to '%s'"
                .formatted(originalPrice, originalCurrency, currency));

        List<Category> categories = findCategories(productRequest.categoryIds());

        // set entity
        product.setName(productRequest.name());
        product.setPrice(price);
        product.setCurrency(currency.getCurrencyCode());
        product.setOriginalPrice(originalPrice);
        product.setOriginalCurrency(originalCurrency.getCurrencyCode());
        product.setCategories(categories);

        return productRepository.save(product);
    }

    private List<Category> findCategories(Set<Long> categoryIds) {
        List<Category> categories = categoryService.findAllById(categoryIds);

        Assert.state(categories.size() == categoryIds.size(),
            "Not all categories were found. Expected: %s, found: %s"
                .formatted(
                    categoryIds.stream().sorted().toList(),
                    categories.stream().map(Category::getId).sorted().toList()
                ));

        return categories;
    }

    @Override
    @Transactional
    public void delete(@NonNull Long id) {
        // in real project consider to use getReferenceById(id)!
        Assert.state(productRepository.existsById(id),
            "Product with id '%d' does not exist"
                .formatted(id));

        productRepository.deleteById(id);
    }

}
