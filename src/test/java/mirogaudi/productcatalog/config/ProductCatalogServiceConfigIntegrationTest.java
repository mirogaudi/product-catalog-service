package mirogaudi.productcatalog.config;

import mirogaudi.productcatalog.ProductCatalogServiceApplication;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.BeanCreationException;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.util.Currency;
import java.util.function.Supplier;

import static mirogaudi.productcatalog.testhelper.Currencies.EUR;
import static mirogaudi.productcatalog.testhelper.Currencies.USD;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = ProductCatalogServiceApplication.class)
@ActiveProfiles("test")
class ProductCatalogServiceConfigIntegrationTest {

    @Autowired
    private Supplier<Currency> baseCurrency;

    @DynamicPropertySource
    static void configureBaseCurrency(DynamicPropertyRegistry registry) {
        registry.add("pcs.base-currency-code", () -> "USD");
    }

    @Test
    void baseCurrency_usesConfiguredCode() {
        assertEquals(USD, baseCurrency.get());
    }

    @Test
    void baseCurrency_defaultsToEur() {
        new ApplicationContextRunner()
            .withUserConfiguration(ProductCatalogServiceConfig.class)
            .run(context ->
                assertEquals(EUR, ((Supplier<?>) context.getBean("baseCurrency", Supplier.class)).get()));
    }

    @Test
    void baseCurrency_rejectsEmptyConfiguredCode() {
        new ApplicationContextRunner()
            .withUserConfiguration(ProductCatalogServiceConfig.class)
            .withPropertyValues("pcs.base-currency-code=")
            .run(context -> assertInstanceOf(BeanCreationException.class, context.getStartupFailure()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"BHD", "XXX"})
    void baseCurrency_rejectsCurrenciesWithUnsupportedFractionDigits(String currencyCode) {
        new ApplicationContextRunner()
            .withUserConfiguration(ProductCatalogServiceConfig.class)
            .withPropertyValues("pcs.base-currency-code=" + currencyCode)
            .run(context -> {
                Throwable startupFailure = context.getStartupFailure();
                assertInstanceOf(BeanCreationException.class, startupFailure);
                assertTrue(startupFailure.getMessage().endsWith("Base currency must have 0 or 2 fraction digits"));
            });
    }

}
