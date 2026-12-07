package mirogaudi.productcatalog.controller;

import io.restassured.RestAssured;
import io.restassured.response.Response;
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

import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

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
            .when()
            .get(API_PRODUCTS + "/1")
            .then()
            .statusCode(200)
            .body("id", equalTo(1))
            .body("name", equalTo("MacBook"))
            .body("originalPrice.toString()", equalTo("1999.99"))
            .body("originalCurrency", equalTo("USD"))
            .body("price.toString()", equalTo("1786.89"))
            .body("currency", equalTo("EUR"))
            .body("categories*.id", hasItems(2, 4))
            .body("categories.find { it.id == 2 }.name", equalTo("Portable computers"))
            .body("categories.find { it.id == 2 }.parentId", equalTo(1))
            .body("categories.find { it.id == 4 }.name", equalTo("Apple"))
            .body("categories.find { it.id == 4 }.parentId", equalTo(null));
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
            .body("name", equalTo("Test Laptop"))
            .body("originalPrice.toString()", equalTo("1299.99"))
            .body("originalCurrency", equalTo("USD"))
            .body("price.toString()", notNullValue())
            .body("currency", equalTo("EUR"))
            .body("categories*.id", hasItems(1, 4))
            .body("categories.find { it.id == 1 }.name", equalTo("Computers"))
            .body("categories.find { it.id == 1 }.parentId", equalTo(null))
            .body("categories.find { it.id == 4 }.name", equalTo("Apple"))
            .body("categories.find { it.id == 4 }.parentId", equalTo(null));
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
            .body("id", equalTo(3))
            .body("name", equalTo("ThinkPad1"))
            .body("originalPrice.toString()", equalTo("1499.99"))
            .body("originalCurrency", equalTo("EUR"))
            .body("price.toString()", equalTo("1499.99"))
            .body("currency", equalTo("EUR"))
            .body("categories*.id", hasItems(1, 5))
            .body("categories.find { it.id == 1 }.name", equalTo("Computers"))
            .body("categories.find { it.id == 1 }.parentId", equalTo(null))
            .body("categories.find { it.id == 5 }.name", equalTo("Lenovo"))
            .body("categories.find { it.id == 5 }.parentId", equalTo(null));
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
        Response response = given()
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
            .post(API_PRODUCTS);

        var tmpProductId = response.jsonPath().getLong("id");

        given()
            .when()
            .delete(API_PRODUCTS + "/" + tmpProductId)
            .then()
            .statusCode(200);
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
