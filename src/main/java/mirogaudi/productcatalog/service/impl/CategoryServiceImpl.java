package mirogaudi.productcatalog.service.impl;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import mirogaudi.productcatalog.domain.Category;
import mirogaudi.productcatalog.dto.CategoryRequest;
import mirogaudi.productcatalog.dto.CategoryResponse;
import mirogaudi.productcatalog.mapper.CategoryMapper;
import mirogaudi.productcatalog.repository.CategoryRepository;
import mirogaudi.productcatalog.repository.ProductRepository;
import mirogaudi.productcatalog.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Validated
@Transactional(readOnly = true)
@RequiredArgsConstructor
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
    public CategoryResponse create(@NonNull CategoryRequest categoryRequest) {
        return categoryMapper.mapToCategoryResponse(
            save(new Category(), categoryRequest)
        );
    }

    @Override
    @Transactional
    public CategoryResponse update(@NonNull Long id,
                                   @NonNull CategoryRequest categoryRequest) {
        Optional<Category> categoryOptional = categoryRepository.findById(id);

        Assert.state(categoryOptional.isPresent(),
            "Category with id '%d' not found"
                .formatted(id));

        return categoryMapper.mapToCategoryResponse(
            save(categoryOptional.get(), categoryRequest)
        );
    }

    private Category save(Category category,
                          CategoryRequest categoryRequest) {
        Long parentId = categoryRequest.parentId();
        Category parent = null;

        if (parentId != null) {
            Assert.isTrue(!parentId.equals(category.getId()),
                "Parent category id '%d' is invalid: category can not be a parent of itself"
                    .formatted(parentId));

            parent = findParent(parentId);
        }

        // set entity
        category.setName(categoryRequest.name());
        category.setParent(parent);

        return categoryRepository.save(category);
    }

    private Category findParent(Long parentId) {
        Optional<Category> parentOptional = categoryRepository.findById(parentId);

        Assert.state(parentOptional.isPresent(),
            "Parent category with id '%d' not found"
                .formatted(parentId));

        return parentOptional.get();
    }

    @Override
    @Transactional
    public void delete(@NonNull Long id) {
        // in real project consider to use getReferenceById(id)!
        Assert.state(categoryRepository.existsById(id),
            "Category with id '%d' does not exist"
                .formatted(id));

        Assert.state(!categoryRepository.existsByParent_Id(id),
            "Category with id '%d' has child category(ies) and can not be deleted"
                .formatted(id));

        Assert.state(!productRepository.existsByCategories_Id(id),
            "Category with id '%d' has linked product(s) and can not be deleted"
                .formatted(id));

        categoryRepository.deleteById(id);
    }

}
