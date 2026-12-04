package mirogaudi.productcatalog.service.impl;

import mirogaudi.productcatalog.domain.Category;
import mirogaudi.productcatalog.dto.CategoryRequest;
import mirogaudi.productcatalog.dto.CategoryResponse;
import mirogaudi.productcatalog.mapper.CategoryMapper;
import mirogaudi.productcatalog.repository.CategoryRepository;
import mirogaudi.productcatalog.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static mirogaudi.productcatalog.testhelper.TestDataFactory.category;
import static mirogaudi.productcatalog.testhelper.TestDataFactory.categoryRequest;
import static mirogaudi.productcatalog.testhelper.TestDataFactory.categoryResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryMapper categoryMapper;

    @InjectMocks
    private CategoryServiceImpl sut;

    @Test
    void findAll() {
        Category parentCategory = category(1L, "Computers", null);
        Category category1 = category(2L, "Portable computers", parentCategory);
        Category category2 = category(3L, "Apple", null);

        CategoryResponse categoryResponse1 = categoryResponse(category1);
        CategoryResponse categoryResponse2 = categoryResponse(category2);

        when(categoryRepository.findAll()).thenReturn(List.of(category1, category2));
        when(categoryMapper.mapToCategoryResponse(category1)).thenReturn(categoryResponse1);
        when(categoryMapper.mapToCategoryResponse(category2)).thenReturn(categoryResponse2);

        List<CategoryResponse> categoryResponses = sut.findAll();

        assertNotNull(categoryResponses);
        assertEquals(2, categoryResponses.size());
        assertEquals(List.of(categoryResponse1, categoryResponse2), categoryResponses);

        verify(categoryRepository).findAll();
        verify(categoryMapper).mapToCategoryResponse(category1);
        verify(categoryMapper).mapToCategoryResponse(category2);
    }

    @Test
    void find_ok() {
        Long id = 1L;
        Category category = category(id);
        CategoryResponse categoryResponse = categoryResponse(category);

        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(categoryMapper.mapToCategoryResponse(category)).thenReturn(categoryResponse);

        Optional<CategoryResponse> categoryResponseOptional = sut.find(id);
        assertTrue(categoryResponseOptional.isPresent());
        assertEquals(categoryResponse, categoryResponseOptional.get());

        verify(categoryRepository).findById(id);
        verify(categoryMapper).mapToCategoryResponse(category);
    }

    @Test
    void find_not_found() {
        Long id = 1L;
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        assertTrue(sut.find(id).isEmpty());

        verify(categoryRepository).findById(id);
        verify(categoryMapper, never()).mapToCategoryResponse(any(Category.class));
    }

    @ParameterizedTest
    @NullSource
    void find_null_id(Long id) {
        assertThrows(IllegalArgumentException.class,
            () -> sut.find(id));
    }

    @Test
    void findAllById_all_found() {
        Set<Long> ids = Set.of(1L, 2L);

        when(categoryRepository.findAllById(ids)).thenReturn(List.of(category(1L), category(2L)));

        List<Category> categories = sut.findAllById(ids);
        assertEquals(2, categories.size());

        verify(categoryRepository).findAllById(ids);
    }

    @Test
    void findAllById_not_all_found() {
        Set<Long> ids = Set.of(1L, 2L, 3L);

        when(categoryRepository.findAllById(ids)).thenReturn(List.of(category(1L), category(2L)));

        List<Category> categories = sut.findAllById(ids);
        assertEquals(2, categories.size());

        verify(categoryRepository).findAllById(ids);
    }

    @ParameterizedTest
    @NullSource
    void findAllById_null_ids(Set<Long> ids) {
        assertThrows(IllegalArgumentException.class,
            () -> sut.findAllById(ids));
    }

    @ParameterizedTest
    @EmptySource
    void findAllById_empty_ids(Set<Long> ids) {
        when(categoryRepository.findAllById(ids)).thenReturn(Collections.emptyList());

        List<Category> categories = sut.findAllById(ids);
        assertTrue(categories.isEmpty());

        verify(categoryRepository).findAllById(ids);
    }

    @Test
    void create() {
        CategoryRequest categoryRequest = categoryRequest("name", 1L);

        Category parentCategory = category(categoryRequest.parentId());
        when(categoryRepository.findById(parentCategory.getId())).thenReturn(Optional.of(parentCategory));

        Category expectedCategory = category(2L, categoryRequest.name(), parentCategory);
        when(categoryRepository.save(any(Category.class))).thenReturn(expectedCategory);

        CategoryResponse expectedCategoryResponse = categoryResponse(expectedCategory);
        when(categoryMapper.mapToCategoryResponse(expectedCategory)).thenReturn(expectedCategoryResponse);

        CategoryResponse createdCategoryResponse = sut.create(categoryRequest);
        assertEquals(expectedCategoryResponse, createdCategoryResponse);

        verify(categoryRepository).findById(categoryRequest.parentId());
        verify(categoryRepository).save(any(Category.class));
        verify(categoryMapper).mapToCategoryResponse(expectedCategory);
    }

    @Test
    void create_null_parentId() {
        CategoryRequest categoryRequest = categoryRequest("name", null);

        Category expectedCategory = category(1L, categoryRequest.name(), null);
        when(categoryRepository.save(any(Category.class))).thenReturn(expectedCategory);

        CategoryResponse expectedCategoryResponse = categoryResponse(expectedCategory);
        when(categoryMapper.mapToCategoryResponse(expectedCategory)).thenReturn(expectedCategoryResponse);

        CategoryResponse createdCategoryResponse = sut.create(categoryRequest);
        assertEquals(expectedCategoryResponse, createdCategoryResponse);

        verify(categoryRepository, never()).findById(categoryRequest.parentId());
        verify(categoryRepository).save(any(Category.class));
        verify(categoryMapper).mapToCategoryResponse(expectedCategory);
    }

    @ParameterizedTest
    @NullSource
    void create_null_categoryRequest(CategoryRequest categoryRequest) {
        assertThrows(IllegalArgumentException.class,
            () -> sut.create(categoryRequest));
    }

    @Test
    void update() {
        Long id = 2L;
        CategoryRequest categoryRequest = categoryRequest("name", 1L);

        Category category = category(id);
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));

        Category parentCategory = category(categoryRequest.parentId());
        when(categoryRepository.findById(categoryRequest.parentId())).thenReturn(Optional.of(parentCategory));

        Category expectedCategory = category(id, categoryRequest.name(), parentCategory);
        when(categoryRepository.save(any(Category.class))).thenReturn(expectedCategory);

        CategoryResponse expectedCategoryResponse = categoryResponse(expectedCategory);
        when(categoryMapper.mapToCategoryResponse(expectedCategory)).thenReturn(expectedCategoryResponse);

        CategoryResponse updatedCategoryResponse = sut.update(id, categoryRequest);
        assertEquals(expectedCategoryResponse, updatedCategoryResponse);

        verify(categoryRepository, times(2)).findById(any(Long.class));
        verify(categoryRepository).save(any(Category.class));
        verify(categoryMapper).mapToCategoryResponse(expectedCategory);
    }

    @ParameterizedTest
    @NullSource
    void update_null_id(Long id) {
        CategoryRequest categoryRequest = mock(CategoryRequest.class);

        assertThrows(IllegalArgumentException.class,
            () -> sut.update(id, categoryRequest));
    }

    @ParameterizedTest
    @NullSource
    void update_null_categoryRequest(CategoryRequest categoryRequest) {
        assertThrows(IllegalArgumentException.class,
            () -> sut.update(1L, categoryRequest));
    }

    @Test
    void update_invalid_id() {
        Long id = 1L;
        CategoryRequest categoryRequest = mock(CategoryRequest.class);

        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class,
            () -> sut.update(id, categoryRequest));

        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void update_invalid_parentId() {
        Long id = 2L;
        CategoryRequest categoryRequest = categoryRequest("name", 1L);

        when(categoryRepository.findById(id)).thenReturn(Optional.of(category(id)));
        when(categoryRepository.findById(categoryRequest.parentId())).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class,
            () -> sut.update(id, categoryRequest));

        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void update_invalid_parentId_self_reference() {
        Long id = 1L;
        CategoryRequest categoryRequest = categoryRequest("name", id);

        when(categoryRepository.findById(id)).thenReturn(Optional.of(category(id)));

        assertThrows(IllegalArgumentException.class,
            () -> sut.update(id, categoryRequest));

        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void delete() {
        Long id = 1L;
        when(categoryRepository.existsById(id)).thenReturn(true);
        when(categoryRepository.existsByParent_Id(id)).thenReturn(false);
        when(productRepository.existsByCategories_Id(id)).thenReturn(false);

        sut.delete(id);

        verify(categoryRepository).deleteById(id);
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
        when(categoryRepository.existsById(id)).thenReturn(false);

        assertThrows(IllegalStateException.class,
            () -> sut.delete(id));

        verify(categoryRepository, never()).deleteById(any(Long.class));
    }

    @Test
    void delete_has_children() {
        Long id = 1L;
        when(categoryRepository.existsById(id)).thenReturn(true);
        when(categoryRepository.existsByParent_Id(id)).thenReturn(true);

        assertThrows(IllegalStateException.class,
            () -> sut.delete(id));

        verify(categoryRepository, never()).deleteById(any(Long.class));
    }

    @Test
    void delete_has_linked_products() {
        Long id = 1L;
        when(categoryRepository.existsById(id)).thenReturn(true);
        when(categoryRepository.existsByParent_Id(id)).thenReturn(false);
        when(productRepository.existsByCategories_Id(id)).thenReturn(true);

        assertThrows(IllegalStateException.class,
            () -> sut.delete(id));

        verify(categoryRepository, never()).deleteById(any(Long.class));
    }

}
