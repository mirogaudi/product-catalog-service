package mirogaudi.productcatalog.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BaseEntityTest {

    @Test
    void hashCode_from_class() {
        BaseEntity entity = new BaseEntity();
        assertEquals(BaseEntity.class.hashCode(), entity.hashCode());
    }
}
