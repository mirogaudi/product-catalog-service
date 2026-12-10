package mirogaudi.productcatalog.controller;

import com.jayway.jsonpath.JsonPath;
import io.restassured.RestAssured;
import mirogaudi.productcatalog.ProductCatalogServiceApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;

/**
 * Rest Assured test based on initial test data, see src/main/resources/db/migration/V2__insert_data.sql
 * Uses an isolated in-memory H2 database to avoid polluting shared test data.
 */
@SpringBootTest(classes = {ProductCatalogServiceApplication.class},
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CategoryControllerIntegrationTest {

    private static final String API_CATEGORIES = "/api/v1/categories";

    private static final String DB_NAME = "pcs-test-category-controller-" + System.currentTimeMillis();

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
    void getCategories() {
        given()
            .when()
            .get(API_CATEGORIES)
            .then()
            .statusCode(200)
            .body("$", hasSize(greaterThan(0)));
    }

    @Test
    void getCategory() {
        given()
            .when()
            .get(API_CATEGORIES + "/2")
            .then()
            .statusCode(200)
            .body("id", is(2))
            .body("name", is("Portable computers"))
            .body("parentId", is(1));
    }

    @Test
    void getCategory_notFound() {
        var nonExistingCategoryId = -123L;

        given()
            .when()
            .get(API_CATEGORIES + "/" + nonExistingCategoryId)
            .then()
            .statusCode(404);
    }

    @Test
    void createCategory() {
        given()
            .contentType("application/json")
            .body("""
                {
                  "name": "Laptops",
                  "parentId": 1
                }
                """)
            .when()
            .post(API_CATEGORIES)
            .then()
            .statusCode(201)
            .body("name", is("Laptops"))
            .body("parentId", is(1));
    }

    @Test
    void createCategory_name_too_short() {
        given()
            .contentType("application/json")
            .body("""
                {
                  "name": "ab"
                }
                """)
            .when()
            .post(API_CATEGORIES)
            .then()
            .statusCode(400);
    }

    @Test
    void createCategory_nonunique_name() {
        given()
            .contentType("application/json")
            .body("""
                {
                  "name": "Computers"
                }
                """)
            .when()
            .post(API_CATEGORIES)
            .then()
            .statusCode(409);
    }

    @Test
    void updateCategory() {
        given()
            .contentType("application/json")
            .body("""
                {
                  "name": "Tablets1",
                  "parentId": 1
                }
                """)
            .when()
            .put(API_CATEGORIES + "/3")
            .then()
            .statusCode(200)
            .body("id", is(3))
            .body("parentId", is(1))
            .body("name", is("Tablets1"));
    }

    @Test
    void updateCategory_remove_Parent() {
        given()
            .contentType("application/json")
            .body("""
                {
                  "name": "Tablets2",
                  "parentId": null
                }
                """)
            .when()
            .put(API_CATEGORIES + "/3")
            .then()
            .statusCode(200)
            .body("id", is(3))
            .body("parentId", is(nullValue()))
            .body("name", is("Tablets2"));
    }

    @Test
    void updateCategory_name_too_short() {
        given()
            .contentType("application/json")
            .body("""
                {
                  "name": "ab"
                }
                """)
            .when()
            .put(API_CATEGORIES + "/1")
            .then()
            .statusCode(400);
    }

    @Test
    void updateCategory_nonexistent() {
        var nonExistingCategoryId = -123L;

        given()
            .contentType("application/json")
            .body("""
                {
                  "name": "Nonexistent"
                }
                """)
            .when()
            .put(API_CATEGORIES + "/" + nonExistingCategoryId)
            .then()
            .statusCode(500);
    }

    @Test
    void deleteCategory() {
        String responseBody = given()
            .contentType("application/json")
            .body("""
                {
                  "name": "Tmp Category"
                }
                """)
            .when()
            .post(API_CATEGORIES)
            .then()
            .statusCode(201)
            .extract()
            .asString();

        Long tmpCategoryId = JsonPath.parse(responseBody).read("$.id", Long.class);

        given()
            .when()
            .delete(API_CATEGORIES + "/" + tmpCategoryId)
            .then()
            .statusCode(200);

        given()
            .when()
            .get(API_CATEGORIES + "/" + tmpCategoryId)
            .then()
            .statusCode(404);
    }

    @Test
    void deleteCategory_nonexistent() {
        var nonExistingCategoryId = -123L;

        given()
            .when()
            .delete(API_CATEGORIES + "/" + nonExistingCategoryId)
            .then()
            .statusCode(500);
    }
}
