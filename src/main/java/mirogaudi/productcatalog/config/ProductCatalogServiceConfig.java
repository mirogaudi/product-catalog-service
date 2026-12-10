package mirogaudi.productcatalog.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.Assert;

import java.util.Currency;
import java.util.List;
import java.util.function.Supplier;

@Configuration
public class ProductCatalogServiceConfig {

    @Value("${pcs.base-currency-code:EUR}")
    private String baseCurrencyCode;

    @Bean
    public Supplier<Currency> baseCurrency() {
        Currency baseCurrency = Currency.getInstance(baseCurrencyCode);

        Assert.state(List.of(0, 2).contains(baseCurrency.getDefaultFractionDigits()),
            "Base currency must have 0 or 2 fraction digits");

        return () -> baseCurrency;
    }

}
