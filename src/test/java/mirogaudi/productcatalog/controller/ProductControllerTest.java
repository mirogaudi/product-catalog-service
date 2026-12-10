package mirogaudi.productcatalog.controller;

import mirogaudi.productcatalog.connector.ConnectorRuntimeException;
import mirogaudi.productcatalog.dto.CategoryResponse;
import mirogaudi.productcatalog.dto.ProductRequest;
import mirogaudi.productcatalog.dto.ProductResponse;
import mirogaudi.productcatalog.service.ProductService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import static mirogaudi.productcatalog.testhelper.Currencies.EUR;
import static mirogaudi.productcatalog.testhelper.Currencies.USD;
import static mirogaudi.productcatalog.testhelper.TestDataFactory.categoryResponse;
import static mirogaudi.productcatalog.testhelper.TestDataFactory.productRequest;
import static mirogaudi.productcatalog.testhelper.TestDataFactory.productResponse;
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

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    private static final String API_PRODUCTS = "/api/v1/products";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProductService productService;

    @AfterEach
    void tearDown() {
        reset(productService);
    }

    @Test
    void getProducts() throws Exception {
        CategoryResponse categoryResponse1 = categoryResponse(1L, "category1", null);
        CategoryResponse categoryResponse2 = categoryResponse(2L, "category2", 1L);

        ProductResponse productResponse1 = productResponse(3L, "product1", new BigDecimal("1.00"), EUR,
            new BigDecimal("2.00"), USD, List.of(categoryResponse1));
        ProductResponse productResponse2 = productResponse(4L, "product2", new BigDecimal("1.00"), EUR,
            new BigDecimal("2.00"), USD, List.of(categoryResponse2));

        given(productService.findAll()).willReturn(List.of(productResponse1, productResponse2));

        mockMvc.perform(get(API_PRODUCTS)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(content().json("""
                [
                   {
                     "id": 3,
                     "name": "product1",
                     "price": 1.00,
                     "currency": "EUR",
                     "originalPrice": 2.00,
                     "originalCurrency": "USD",
                     "categories": [
                       {
                         "id": 1,
                         "name": "category1",
                         "parentId": null
                       }
                     ]
                   },
                   {
                     "id": 4,
                     "name": "product2",
                     "price": 1.00,
                     "currency": "EUR",
                     "originalPrice": 2.00,
                     "originalCurrency": "USD",
                     "categories": [
                       {
                         "id": 2,
                         "name": "category2",
                         "parentId": 1
                       }
                     ]
                   }
                 ]
                """, JsonCompareMode.STRICT));

        verify(productService).findAll();
    }

    @Test
    void getProduct() throws Exception {
        Long id = 3L;

        CategoryResponse categoryResponse = categoryResponse(2L, "category", 1L);
        ProductResponse productResponse = productResponse(id, "product", new BigDecimal("1.00"), EUR,
            new BigDecimal("2.00"), USD, List.of(categoryResponse));
        given(productService.find(id)).willReturn(Optional.of(productResponse));

        mockMvc.perform(get(API_PRODUCTS + "/" + id)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().json("""
                {
                  "id": 3,
                  "name": "product",
                  "price": 1.00,
                  "currency": "EUR",
                  "originalPrice": 2.00,
                  "originalCurrency": "USD",
                  "categories": [
                    {
                      "id": 2,
                      "name": "category",
                      "parentId": 1
                    }
                  ]
                }
                """, JsonCompareMode.STRICT));

        verify(productService).find(id);
    }

    @Test
    void getProduct_notFound() throws Exception {
        Long nonExistingProductId = -123L;

        given(productService.find(nonExistingProductId)).willReturn(Optional.empty());

        mockMvc.perform(get(API_PRODUCTS + "/" + nonExistingProductId)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());

        verify(productService).find(nonExistingProductId);
    }

    @Test
    void createProduct() throws Exception {
        List<CategoryResponse> categories = List.of(
            categoryResponse(1L, "category1", null),
            categoryResponse(2L, "category2", 1L)
        );
        ProductResponse productResponse = productResponse(2L, "product", new BigDecimal("1.00"), EUR,
            new BigDecimal("2.00"), USD, categories);
        given(productService.create(any(ProductRequest.class))).willReturn(productResponse);

        mockMvc.perform(post(API_PRODUCTS)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                       "name": "product",
                       "originalPrice": 2,
                       "originalCurrency": "USD",
                       "categoryIds": [
                         1,
                         2
                       ]
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(content().json("""
                {
                  "id": 2,
                  "name": "product",
                  "price": 1.00,
                  "currency": "EUR",
                  "originalPrice": 2.00,
                  "originalCurrency": "USD",
                  "categories": [
                    {
                      "id": 1,
                      "name": "category1",
                      "parentId": null
                    },
                    {
                      "id": 2,
                      "name": "category2",
                      "parentId": 1
                    }
                  ]
                }
                """, JsonCompareMode.STRICT));

        verify(productService).create(any(ProductRequest.class));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("badRequests")
    void createProduct_badRequest(String testCase, ProductRequest productRequest) throws Exception {
        mockMvc.perform(post(API_PRODUCTS)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(productRequest)))
            .andExpect(status().isBadRequest());

        verify(productService, never()).create(any(ProductRequest.class));
    }

    @Test
    void createProduct_badGateway() throws Exception {
        given(productService.create(any(ProductRequest.class))).willThrow(ConnectorRuntimeException.class);

        mockMvc.perform(post(API_PRODUCTS)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                       "name": "product",
                       "originalPrice": 2,
                       "originalCurrency": "USD",
                       "categoryIds": [
                         1,
                         2
                       ]
                    }
                    """))
            .andExpect(status().isBadGateway());

        verify(productService).create(any(ProductRequest.class));
    }

    @Test
    void createProduct_internalServerError() throws Exception {
        given(productService.create(any(ProductRequest.class))).willThrow(RuntimeException.class);

        mockMvc.perform(post(API_PRODUCTS)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                       "name": "product",
                       "originalPrice": 2,
                       "originalCurrency": "USD",
                       "categoryIds": [
                         1,
                         2
                       ]
                    }
                    """))
            .andExpect(status().isInternalServerError());

        verify(productService).create(any(ProductRequest.class));
    }

    @Test
    void updateProduct() throws Exception {
        Long id = 2L;
        List<CategoryResponse> categories = List.of(
            categoryResponse(1L, "category1", null),
            categoryResponse(2L, "category2", 1L)
        );
        ProductResponse productResponse = productResponse(id, "product", new BigDecimal("1.00"), EUR,
            new BigDecimal("2.00"), USD, categories);
        given(productService.update(eq(id), any(ProductRequest.class))).willReturn(productResponse);

        mockMvc.perform(put(API_PRODUCTS + "/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                       "name": "product",
                       "originalPrice": 2,
                       "originalCurrency": "USD",
                       "categoryIds": [
                         1,
                         2
                       ]
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(content().json("""
                {
                  "id": 2,
                  "name": "product",
                  "price": 1.00,
                  "currency": "EUR",
                  "originalPrice": 2.00,
                  "originalCurrency": "USD",
                  "categories": [
                    {
                      "id": 1,
                      "name": "category1",
                      "parentId": null
                    },
                    {
                      "id": 2,
                      "name": "category2",
                      "parentId": 1
                    }
                  ]
                }
                """, JsonCompareMode.STRICT));

        verify(productService).update(eq(id), any(ProductRequest.class));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("badRequests")
    void updateProduct_badRequest(String testCase, ProductRequest productRequest) throws Exception {
        mockMvc.perform(put(API_PRODUCTS + "/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(productRequest)))
            .andExpect(status().isBadRequest());

        verify(productService, never()).update(anyLong(), any(ProductRequest.class));
    }

    @Test
    void deleteProduct() throws Exception {
        Long productId = 1L;

        mockMvc.perform(delete(API_PRODUCTS + "/" + productId)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());

        verify(productService).delete(productId);
    }

    private String toJson(ProductRequest productRequest) {
        return objectMapper.writeValueAsString(productRequest);
    }

    private static Stream<Arguments> badRequests() {
        BigDecimal originalPrice = new BigDecimal("2.00");
        String originalCurrency = USD.getCurrencyCode();

        return Stream.of(
            Arguments.of("name: null", productRequest(null, originalPrice, originalCurrency, Set.of(1L))),
            Arguments.of("name: empty", productRequest("", originalPrice, originalCurrency, Set.of(1L))),
            Arguments.of("name: blank", productRequest(" ", originalPrice, originalCurrency, Set.of(1L))),
            Arguments.of("name: too short", productRequest("a".repeat(2), originalPrice, originalCurrency, Set.of(1L))),
            Arguments.of("name: too long", productRequest("a".repeat(257), originalPrice, originalCurrency, Set.of(1L))),

            Arguments.of("originalPrice: null", productRequest("product", null, originalCurrency, Set.of(1L))),
            Arguments.of("originalPrice: negative", productRequest("product", originalPrice.negate(), originalCurrency, Set.of(1L))),

            Arguments.of("originalCurrency: null", productRequest("product", originalPrice, null, Set.of(1L))),
            Arguments.of("originalCurrency: empty", productRequest("product", originalPrice, "", Set.of(1L))),
            Arguments.of("originalCurrency: blank", productRequest("product", originalPrice, " ", Set.of(1L))),
            Arguments.of("originalCurrency: numeric", productRequest("product", originalPrice, "123", Set.of(1L))),
            Arguments.of("originalCurrency: low case", productRequest("product", originalPrice, "usd", Set.of(1L))),
            Arguments.of("originalCurrency: too short", productRequest("product", originalPrice, "US", Set.of(1L))),
            Arguments.of("originalCurrency: too long", productRequest("product", originalPrice, "USDD", Set.of(1L))),
            Arguments.of("originalCurrency: nonexistent", productRequest("product", originalPrice, "ZZZ", Set.of(1L))),

            Arguments.of("categoryIds: null", productRequest("product", originalPrice, originalCurrency, null)),
            Arguments.of("categoryIds: empty", productRequest("product", originalPrice, originalCurrency, Set.of())),
            Arguments.of("categoryIds: contains null", productRequest("product", originalPrice, originalCurrency, new HashSet<>(Arrays.asList(null, 1L))))
        );
    }

}
