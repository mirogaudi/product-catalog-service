package mirogaudi.productcatalog.dto;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static mirogaudi.productcatalog.testhelper.TestDataFactory.categoryRequest;
import static mirogaudi.productcatalog.testhelper.ValidationTestHelper.assertPropertyInvalid;
import static mirogaudi.productcatalog.testhelper.ValidationTestHelper.assertPropertyValid;

class CategoryRequestTest {

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    void categoryRequest_null_or_blank_name(String name) {
        CategoryRequest request = categoryRequest(name, null);

        assertPropertyInvalid(request, "name");
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 129})
    void categoryRequest_invalid_name_length(int length) {
        String name = "a".repeat(length);
        CategoryRequest request = categoryRequest(name, null);

        assertPropertyInvalid(request, "name");
    }

    @ParameterizedTest
    @ValueSource(ints = {3, 128})
    void categoryRequest_valid_name_length(int length) {
        String name = "a".repeat(length);
        CategoryRequest request = categoryRequest(name, null);

        assertPropertyValid(request, "name");
    }

    @Test
    void categoryRequest_should_allow_null_parentId() {
        CategoryRequest request = categoryRequest("category", null);

        assertPropertyValid(request, "parentId");
    }
}
