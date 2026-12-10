package mirogaudi.productcatalog.controller;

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
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static mirogaudi.productcatalog.testhelper.TestDataFactory.categoryResponse;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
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
        given(categoryService.findAll()).willReturn(List.of(
            categoryResponse(1L, "parentCategory", null),
            categoryResponse(2L, "category1", 1L),
            categoryResponse(3L, "category2", 2L)
        ));

        mockMvc.perform(get(API_CATEGORIES)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(3)))
            .andExpect(content().json("""
                [
                   {
                     "id": 1,
                     "name": "parentCategory",
                     "parentId": null
                   },
                   {
                     "id": 2,
                     "name": "category1",
                     "parentId": 1
                   },
                   {
                     "id": 3,
                     "name": "category2",
                     "parentId": 2
                   }
                ]
                """, JsonCompareMode.STRICT));

        verify(categoryService).findAll();
    }

    @Test
    void getCategory() throws Exception {
        Long id = 2L;

        CategoryResponse categoryResponse = categoryResponse(id, "category", 1L);
        given(categoryService.find(id)).willReturn(Optional.of(categoryResponse));

        mockMvc.perform(get(API_CATEGORIES + "/" + id)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().json("""
                {
                  "id": 2,
                  "name": "category",
                  "parentId": 1
                }
                """, JsonCompareMode.STRICT));

        verify(categoryService).find(id);
    }

    @Test
    void getCategory_notFound() throws Exception {
        Long nonExistingCategoryId = -123L;

        given(categoryService.find(nonExistingCategoryId)).willReturn(Optional.empty());

        mockMvc.perform(get(API_CATEGORIES + "/" + nonExistingCategoryId)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());

        verify(categoryService).find(nonExistingCategoryId);
    }

    @Test
    void createCategory() throws Exception {
        CategoryResponse categoryResponse = categoryResponse(2L, "category", 1L);
        given(categoryService.create(any(CategoryRequest.class))).willReturn(categoryResponse);

        mockMvc.perform(post(API_CATEGORIES)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "category",
                      "parentId": 1
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(content().json("""
                {
                  "id": 2,
                  "name": "category",
                  "parentId": 1
                }
                """, JsonCompareMode.STRICT));

        verify(categoryService).create(any(CategoryRequest.class));
    }

    @Test
    void createCategory_badRequest_name_too_short() throws Exception {
        mockMvc.perform(post(API_CATEGORIES)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "ab"
                    }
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
        given(categoryService.create(any(CategoryRequest.class))).willThrow(clazz);

        mockMvc.perform(post(API_CATEGORIES)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "category"
                    }
                    """))
            .andExpect(status().isConflict());

        verify(categoryService).create(any(CategoryRequest.class));
    }

    @Test
    void updateCategory() throws Exception {
        Long id = 2L;
        CategoryResponse categoryResponse = categoryResponse(id, "category", 1L);
        given(categoryService.update(eq(id), any(CategoryRequest.class))).willReturn(categoryResponse);

        mockMvc.perform(put(API_CATEGORIES + "/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "category",
                      "parentId": 1
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(content().json("""
                {
                  "id": 2,
                  "name": "category",
                  "parentId": 1
                }
                """, JsonCompareMode.STRICT));

        verify(categoryService).update(eq(id), any(CategoryRequest.class));
    }

    @Test
    void updateCategory_badRequest_name_too_short() throws Exception {
        mockMvc.perform(put(API_CATEGORIES + "/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "ab"
                    }
                    """))
            .andExpect(status().isBadRequest());

        verify(categoryService, never()).update(anyLong(), any(CategoryRequest.class));
    }

    @Test
    void deleteCategory() throws Exception {
        Long categoryId = 1L;

        mockMvc.perform(delete(API_CATEGORIES + "/" + categoryId)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());

        verify(categoryService).delete(categoryId);
    }

}
