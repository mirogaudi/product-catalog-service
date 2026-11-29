package mirogaudi.productcatalog.service;

import mirogaudi.productcatalog.domain.Category;
import mirogaudi.productcatalog.dto.CategoryResponse;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Service for CRUD operations with a category.
 */
public interface CategoryService {

    /**
     * Finds all categories.
     *
     * @return a list of category response DTOs
     */
    List<CategoryResponse> findAll();

    /**
     * Finds a category.
     *
     * @param id category id
     * @return a category response DTO
     */
    Optional<CategoryResponse> find(Long id);

    /**
     * Finds categories by their IDs.
     *
     * @return a list of categories
     */
    List<Category> findAllById(Set<Long> ids);

    /**
     * Creates a category.
     *
     * @param name     category name
     * @param parentId parent category id, can be null
     * @return created category response DTO
     */
    CategoryResponse create(String name,
                            Long parentId);

    /**
     * Updates a category.
     *
     * @param id       category id
     * @param name     category name
     * @param parentId parent category id, can be null
     * @return updated category response DTO
     */
    CategoryResponse update(Long id, String name,
                            Long parentId);

    /**
     * Deletes a category.
     *
     * @param id category id
     */
    void delete(Long id);

}
