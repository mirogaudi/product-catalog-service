package mirogaudi.productcatalog.service;

import mirogaudi.productcatalog.dto.ProductResponse;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Service for CRUD operations with a product.
 */
public interface ProductService {

    /**
     * Finds all products.
     *
     * @return a list of product response DTOs
     */
    List<ProductResponse> findAll();

    /**
     * Finds a product.
     *
     * @param id product id
     * @return a product response DTO
     */
    Optional<ProductResponse> find(Long id);

    /**
     * Creates a product.
     *
     * @param name             product name
     * @param originalPrice    product original price
     * @param originalCurrency product original currency
     * @param categoryIds      a set of IDs of categories
     * @return created product response DTO
     */
    ProductResponse create(String name,
                           BigDecimal originalPrice,
                           Currency originalCurrency,
                           Set<Long> categoryIds);

    /**
     * Updates a product.
     *
     * @param id               product id
     * @param name             product name
     * @param originalPrice    product original price
     * @param originalCurrency product original currency
     * @param categoryIds      a set of IDs of categories
     * @return updated product response DTO
     */
    ProductResponse update(Long id,
                           String name,
                           BigDecimal originalPrice,
                           Currency originalCurrency,
                           Set<Long> categoryIds);

    /**
     * Deletes a product.
     *
     * @param id product id
     */
    void delete(Long id);

}
