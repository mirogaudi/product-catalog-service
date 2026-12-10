package mirogaudi.productcatalog.controller;

import com.jayway.jsonpath.JsonPath;
import io.restassured.RestAssured;
import mirogaudi.productcatalog.ProductCatalogServiceApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static io.restassured.common.config.NumberReturnType.BIG_DECIMAL;
import static io.restassured.config.JsonConfig.jsonConfig;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;

/**
 * Rest Assured test based on initial test data, see src/main/resources/db/migration/V2__insert_data.sql
 * Uses an isolated in-memory H2 database to avoid polluting shared test data.
 */
@SpringBootTest(classes = {ProductCatalogServiceApplication.class},
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ProductControllerIntegrationTest {

    private static final String API_PRODUCTS = "/api/v1/products";

    private static final String DB_NAME = "pcs-test-product-controller" + System.currentTimeMillis();

    @DynamicPropertySource
    static void configureDataSource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> "jdbc:h2:mem:" + DB_NAME);
    }

    @LocalServerPort
    int port;

    @BeforeEach
    void setUp() {
        RestAssured.baseURI = "http://localhost:" + port + "/pcs";
    }

    @Test
    void getProducts() {
        given()
            .when()
            .get(API_PRODUCTS)
            .then()
            .statusCode(200)
            .body("$", hasSize(greaterThan(0)));
    }

    @Test
    void getProduct() {
        given()
            .config(RestAssured.config().jsonConfig(jsonConfig().numberReturnType(BIG_DECIMAL)))
            .when()
            .get(API_PRODUCTS + "/1")
            .then()
            .statusCode(200)
            .body("id", is(1))
            .body("name", is("MacBook"))
            .body("originalPrice", is(new BigDecimal("1999.99")))
            .body("originalCurrency", is("USD"))
            .body("price", is(new BigDecimal("1786.89")))
            .body("currency", is("EUR"))
            .body("categories[*].id", hasItems(2, 4))
            .body("categories[?(@.id == 2)].name", hasItem("Portable computers"))
            .body("categories[?(@.id == 2)].parentId", hasItem(1))
            .body("categories[?(@.id == 4)].name", hasItem("Apple"))
            .body("categories[?(@.id == 4)].parentId", hasItem(nullValue()));
    }

    @Test
    void getProduct_notFound() {
        var nonExistingProductId = -123L;

        given()
            .when()
            .get(API_PRODUCTS + "/" + nonExistingProductId)
            .then()
            .statusCode(404);
    }

    @Test
    void createProduct() {
        given()
            .config(RestAssured.config().jsonConfig(jsonConfig().numberReturnType(BIG_DECIMAL)))
            .contentType("application/json")
            .body("""
                {
                  "name": "Test Laptop",
                  "originalPrice": 1299.99,
                  "originalCurrency": "USD",
                  "categoryIds": [1, 4]
                }
                """)
            .when()
            .post(API_PRODUCTS)
            .then()
            .statusCode(201)
            .body("name", is("Test Laptop"))
            .body("originalPrice", is(new BigDecimal("1299.99")))
            .body("originalCurrency", is("USD"))
            .body("price", is(notNullValue()))
            .body("currency", is("EUR"))
            .body("categories[*].id", hasItems(1, 4))
            .body("categories[?(@.id == 1)].name", hasItem("Computers"))
            .body("categories[?(@.id == 1)].parentId", hasItem(nullValue()))
            .body("categories[?(@.id == 4)].name", hasItem("Apple"))
            .body("categories[?(@.id == 4)].parentId", hasItem(nullValue()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("badRequests")
    void createProduct_badRequest(String testCase, String requestBody) {
        given()
            .contentType("application/json")
            .body(requestBody)
            .when()
            .post(API_PRODUCTS)
            .then()
            .statusCode(400);
    }

    @Test
    void createProduct_nonunique_name() {
        given()
            .contentType("application/json")
            .body("""
                {
                  "name": "iPad",
                  "originalPrice": 99.99,
                  "originalCurrency": "USD",
                  "categoryIds": [1]
                }
                """)
            .when()
            .post(API_PRODUCTS)
            .then()
            .statusCode(409);
    }

    @Test
    void updateProduct() {
        given()
            .config(RestAssured.config().jsonConfig(jsonConfig().numberReturnType(BIG_DECIMAL)))
            .contentType("application/json")
            .body("""
                {
                  "name": "ThinkPad1",
                  "originalPrice": 1499.99,
                  "originalCurrency": "EUR",
                  "categoryIds": [1, 5]
                }
                """)
            .when()
            .put(API_PRODUCTS + "/3")
            .then()
            .statusCode(200)
            .body("id", is(3))
            .body("name", is("ThinkPad1"))
            .body("originalPrice", is(new BigDecimal("1499.99")))
            .body("originalCurrency", is("EUR"))
            .body("price", is(new BigDecimal("1499.99")))
            .body("currency", is("EUR"))
            .body("categories[*].id", hasItems(1, 5))
            .body("categories[?(@.id == 1)].name", hasItem("Computers"))
            .body("categories[?(@.id == 1)].parentId", hasItem(nullValue()))
            .body("categories[?(@.id == 5)].name", hasItem("Lenovo"))
            .body("categories[?(@.id == 5)].parentId", hasItem(nullValue()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("badRequests")
    void updateProduct_badRequest(String testCase, String requestBody) {
        given()
            .contentType("application/json")
            .body(requestBody)
            .when()
            .put(API_PRODUCTS + "/1")
            .then()
            .statusCode(400);
    }

    @Test
    void updateProduct_nonexistent() {
        var nonExistingProductId = -123L;

        given()
            .contentType("application/json")
            .body("""
                {
                  "name": "Nonexistent",
                  "originalPrice": 99.99,
                  "originalCurrency": "USD",
                  "categoryIds": [1]
                }
                """)
            .when()
            .put(API_PRODUCTS + "/" + nonExistingProductId)
            .then()
            .statusCode(500);
    }

    @Test
    void deleteProduct() {
        String responseBody = given()
            .contentType("application/json")
            .body("""
                {
                  "name": "Tmp Product",
                  "originalPrice": 1.00,
                  "originalCurrency": "EUR",
                  "categoryIds": [1]
                }
                """)
            .when()
            .post(API_PRODUCTS)
            .then()
            .statusCode(201)
            .extract()
            .asString();

        var tmpProductId = JsonPath.parse(responseBody).read("$.id", Long.class);

        given()
            .when()
            .delete(API_PRODUCTS + "/" + tmpProductId)
            .then()
            .statusCode(200);

        given()
            .when()
            .get(API_PRODUCTS + "/" + tmpProductId)
            .then()
            .statusCode(404);
    }

    @Test
    void deleteProduct_nonexistent() {
        var nonExistingProductId = -123L;

        given()
            .when()
            .delete(API_PRODUCTS + "/" + nonExistingProductId)
            .then()
            .statusCode(500);
    }

    private static Stream<Arguments> badRequests() {
        return Stream.of(
            Arguments.of("name: too short", """
                {
                  "name": "ab",
                  "originalPrice": 99.99,
                  "originalCurrency": "USD",
                  "categoryIds": [1]
                }
                """),
            Arguments.of("originalCurrency: nonexistent", """
                {
                  "name": "product",
                  "originalPrice": 99.99,
                  "originalCurrency": "ZZZ",
                  "categoryIds": [1]
                }
                """),
            Arguments.of("categoryIds: empty", """
                {
                  "name": "Valid product",
                  "originalPrice": 99.99,
                  "originalCurrency": "USD",
                  "categoryIds": []
                }
                """)
        );
    }

}
