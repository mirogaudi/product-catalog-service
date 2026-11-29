package mirogaudi.productcatalog.controller;

import mirogaudi.productcatalog.domain.Category;
import mirogaudi.productcatalog.dto.CategoryRequest;
import mirogaudi.productcatalog.dto.CategoryResponse;
import mirogaudi.productcatalog.service.CategoryService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static mirogaudi.productcatalog.testhelper.TestDataFactory.category;
import static mirogaudi.productcatalog.testhelper.TestDataFactory.categoryRequest;
import static mirogaudi.productcatalog.testhelper.TestDataFactory.categoryResponse;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CategoryController.class)
class CategoryControllerTest {

    private static final String API_CATEGORIES = "/api/v1/categories";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService categoryService;

    @AfterEach
    void tearDown() {
        reset(categoryService);
    }

    @Test
    void getCategories() throws Exception {
        Category parentCategory = category(1L, "parentCategory", null);
        Category category1 = category(2L, "category1", parentCategory);
        Category category2 = category(3L, "category2", category1);

        given(categoryService.findAll()).willReturn(List.of(
            categoryResponse(parentCategory),
            categoryResponse(category1),
            categoryResponse(category2)
        ));

        mockMvc.perform(get(API_CATEGORIES)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(3)))
            .andExpect(content().json("""
                [
                    {"id":1,"name":"parentCategory","parentId":null},
                    {"id":2,"name":"category1","parentId":1},
                    {"id":3,"name":"category2","parentId":2}
                ]
                """));

        verify(categoryService).findAll();
    }

    @Test
    void getCategory_ok() throws Exception {
        Category parentCategory = category(1L, "parentCategory", null);
        Category category = category(2L, "category", parentCategory);
        CategoryResponse categoryResponse = categoryResponse(category);

        given(categoryService.find(category.getId())).willReturn(Optional.of(categoryResponse));

        mockMvc.perform(get(API_CATEGORIES + "/" + category.getId())
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().json("""
                {"id":2,"name":"category","parentId":1}
                """));

        verify(categoryService).find(category.getId());
    }

    @Test
    void getCategory_notFound() throws Exception {
        var nonExistingCategoryId = -123L;

        given(categoryService.find(nonExistingCategoryId)).willReturn(Optional.empty());

        mockMvc.perform(get(API_CATEGORIES + "/" + nonExistingCategoryId)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());

        verify(categoryService).find(nonExistingCategoryId);
    }

    @Test
    void createCategory() throws Exception {
        Category parentCategory = category(1L, "parentCategory", null);
        Category category = category(2L, "category", parentCategory);
        CategoryResponse categoryResponse = categoryResponse(category);

        CategoryRequest categoryRequest = categoryRequest(category.getName(), parentCategory.getId());
        given(categoryService.create(categoryRequest)).willReturn(categoryResponse);

        mockMvc.perform(post(API_CATEGORIES)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"category","parentId":1}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id", greaterThan(0)))
            .andExpect(jsonPath("$.name", is(category.getName())))
            .andExpect(jsonPath("$.parentId", is(parentCategory.getId().intValue())));

        verify(categoryService).create(categoryRequest);
    }

    @Test
    void createCategory_nameTooShort() throws Exception {
        mockMvc.perform(post(API_CATEGORIES)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"ab"}
                    """))
            .andExpect(status().isBadRequest());

        verify(categoryService, never()).create(any(CategoryRequest.class));
    }

    @ParameterizedTest
    @ValueSource(classes = {
        ConcurrencyFailureException.class,
        DataIntegrityViolationException.class
    })
    void createCategory_conflict(Class<? extends Throwable> clazz) throws Exception {
        Category category = category(1L, "category", null);

        CategoryRequest categoryRequest = new CategoryRequest(category.getName(), null);
        given(categoryService.create(categoryRequest)).willThrow(clazz);

        mockMvc.perform(post(API_CATEGORIES)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"category"}
                    """))
            .andExpect(status().isConflict());

        verify(categoryService).create(categoryRequest);
    }

    @Test
    void updateCategory() throws Exception {
        Category parentCategory = category(1L, "parentCategory", null);
        Category category = category(2L, "category", parentCategory);
        CategoryResponse categoryResponse = categoryResponse(category);

        CategoryRequest categoryRequest = categoryRequest(category.getName(), parentCategory.getId());
        given(categoryService.update(category.getId(), categoryRequest)).willReturn(categoryResponse);

        mockMvc.perform(put(API_CATEGORIES + "/" + category.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"category","parentId":1}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id", is(category.getId().intValue())))
            .andExpect(jsonPath("$.name", is(category.getName())))
            .andExpect(jsonPath("$.parentId", is(parentCategory.getId().intValue())));

        verify(categoryService).update(category.getId(), categoryRequest);
    }

    @Test
    void updateCategory_nameTooShort() throws Exception {
        mockMvc.perform(put(API_CATEGORIES + "/" + 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"ab"}
                    """))
            .andExpect(status().isBadRequest());

        verify(categoryService, never()).update(anyLong(), any(CategoryRequest.class));
    }

    @Test
    void deleteCategory() throws Exception {
        var categoryId = 1L;

        mockMvc.perform(delete(API_CATEGORIES + "/" + categoryId)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());

        verify(categoryService).delete(categoryId);
    }

}
