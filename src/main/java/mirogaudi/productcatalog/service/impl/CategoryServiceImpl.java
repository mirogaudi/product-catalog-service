package mirogaudi.productcatalog.service.impl;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import mirogaudi.productcatalog.domain.Category;
import mirogaudi.productcatalog.dto.CategoryResponse;
import mirogaudi.productcatalog.mapper.CategoryMapper;
import mirogaudi.productcatalog.repository.CategoryRepository;
import mirogaudi.productcatalog.repository.ProductRepository;
import mirogaudi.productcatalog.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    private final CategoryMapper categoryMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll().stream()
            .map(categoryMapper::mapToCategoryResponse)
            .toList();
    }

    @Override
    public Optional<CategoryResponse> find(@NonNull Long id) {
        return categoryRepository.findById(id)
            .map(categoryMapper::mapToCategoryResponse);
    }

    @Override
    public List<Category> findAllById(@NonNull Set<Long> ids) {
        return categoryRepository.findAllById(ids);
    }

    @Override
    @Transactional
    public CategoryResponse create(@NonNull String name,
                                   Long parentId) {
        Category category = new Category();

        return categoryMapper.mapToCategoryResponse(save(category, name, parentId));
    }

    @Override
    @Transactional
    public CategoryResponse update(@NonNull Long id,
                                   @NonNull String name,
                                   Long parentId) {
        Category category = categoryRepository.findById(id).orElse(null);

        Assert.state(category != null, String.format(
            "Category with id '%d' not found", id));

        return categoryMapper.mapToCategoryResponse(save(category, name, parentId));
    }

    private Category save(Category category,
                          String name,
                          Long parentId) {
        category.setName(name);

        Category parent = null;
        if (parentId != null) {
            Assert.isTrue(!parentId.equals(category.getId()), String.format(
                "Parent category id '%d' is invalid: category can not be a parent of itself", parentId));

            parent = categoryRepository.findById(parentId).orElse(null);

            Assert.state(parent != null, String.format(
                "Parent category with id '%d' not found", parentId));
        }
        category.setParent(parent);

        return categoryRepository.save(category);
    }

    @Override
    @Transactional
    public void delete(@NonNull Long id) {
        // in real project consider to use getReferenceById(id)!
        Assert.state(categoryRepository.existsById(id), String.format(
            "Category with id '%d' does not exist", id));

        Assert.state(!categoryRepository.existsByParent_Id(id), String.format(
            "Category with id '%d' has child category(ies) and can not be deleted", id));

        Assert.state(!productRepository.existsByCategories_Id(id), String.format(
            "Category with id '%d' has linked product(s) and can not be deleted", id));

        categoryRepository.deleteById(id);
    }

}
