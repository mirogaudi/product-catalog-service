package mirogaudi.productcatalog.util.currency;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CurrencyCodeValidatorTest {

    private final CurrencyCodeValidator validator = new CurrencyCodeValidator();

    @ParameterizedTest
    @NullSource
    void isValid_trueForNull(String value) {
        assertTrue(validator.isValid(value, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "123", "usd", "US", "USDD", "ZZZ"})
    void isValid_falseForInvalidCurrencyCodes(String currencyCode) {
        assertFalse(validator.isValid(currencyCode, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"USD", "EUR"})
    void isValid_returnsTrueForValidCurrencyCodes(String currencyCode) {
        assertTrue(validator.isValid(currencyCode, null));
    }

}
