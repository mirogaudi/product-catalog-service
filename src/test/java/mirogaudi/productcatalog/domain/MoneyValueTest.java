package mirogaudi.productcatalog.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.Currency;

import static java.math.BigDecimal.ONE;
import static mirogaudi.productcatalog.testhelper.Currencies.USD;
import static mirogaudi.productcatalog.testhelper.Currencies.getCurrency;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoneyValueTest {

    @ParameterizedTest
    @NullSource
    void constructor_rejectsNullAmount(BigDecimal amount) {
        assertThrows(IllegalArgumentException.class,
            () -> new MoneyValue(amount, USD));
    }

    @ParameterizedTest
    @NullSource
    void constructor_rejectsNullCurrency(Currency currency) {
        assertThrows(IllegalArgumentException.class,
            () -> new MoneyValue(ONE, currency));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "BHD", // 3 fraction digits
        "XXX" // undefined fraction digits
    })
    void constructor_rejectsCurrencyWithUnsupportedFractionDigits(String currencyCode) {
        Currency currency = getCurrency(currencyCode);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> new MoneyValue(ONE, currency));

        assertEquals("Currency must have 0 or 2 fraction digits", exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "-0.01"})
    void constructor_rejectsNegativeAmount(String amountValue) {
        BigDecimal amount = new BigDecimal(amountValue);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> new MoneyValue(amount, USD));

        assertEquals("Amount must be positive or zero", exception.getMessage());
    }

    @ParameterizedTest
    @CsvSource({
        "USD, 12.301",
        "JPY, 12.01"
    })
    void constructor_rejects_AmountWithExcessFractionDigits(String currencyCode,
                                                            String amountValue) {
        BigDecimal amount = new BigDecimal(amountValue);
        Currency currency = getCurrency(currencyCode);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> new MoneyValue(amount, currency));

        assertEquals("Amount must have at most %d fraction digits for currency '%s'"
            .formatted(currency.getDefaultFractionDigits(), currency), exception.getMessage());
    }

    @ParameterizedTest
    @CsvSource({
        "USD, 0, 0.00",
        "USD, 12.0, 12.00",
        "USD, 12.3, 12.30",
        "USD, 12.00, 12.00",
        "USD, 12.000, 12.00",
        "JPY, 0, 0",
        "JPY, 12.0, 12",
        "JPY, 12.00, 12",
    })
    void constructor_normalizesAmountToCurrencyDefaultFractionDigits(String currencyCode,
                                                                     String amount,
                                                                     String normalizedAmount) {
        MoneyValue moneyValue = new MoneyValue(new BigDecimal(amount), Currency.getInstance(currencyCode));

        assertEquals(new BigDecimal(normalizedAmount), moneyValue.amount());
    }

    @Test
    void constructor_normalizedAmountsAreEqual() {
        MoneyValue first = new MoneyValue(new BigDecimal("1.00"), Currency.getInstance("USD"));
        MoneyValue second = new MoneyValue(new BigDecimal("1"), Currency.getInstance("USD"));

        assertEquals(new BigDecimal("1.00"), first.amount());
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

}
