package mirogaudi.productcatalog.service.impl;

import mirogaudi.productcatalog.connector.ConnectorRuntimeException;
import mirogaudi.productcatalog.connector.RatesServiceConnector;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Currency;

import static java.math.BigDecimal.ONE;
import static mirogaudi.productcatalog.testhelper.Currencies.EUR;
import static mirogaudi.productcatalog.testhelper.Currencies.USD;
import static mirogaudi.productcatalog.testhelper.Currencies.getCurrency;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CurrencyExchangeServiceImplTest {

    @Mock
    private RatesServiceConnector ratesServiceConnector;

    @InjectMocks
    private CurrencyExchangeServiceImpl sut;

    @ParameterizedTest
    @NullSource
    void convert_null_amount(BigDecimal amount) {
        assertThrows(IllegalArgumentException.class,
            () -> sut.convert(amount, USD, EUR));
    }

    @Test
    void convert_negative_amount() {
        BigDecimal amount = new BigDecimal("-1.00");

        assertThrows(IllegalArgumentException.class,
            () -> sut.convert(amount, USD, EUR));
    }

    @ParameterizedTest
    @NullSource
    void convert_null_fromCurrency(Currency fromCurrency) {
        assertThrows(IllegalArgumentException.class,
            () -> sut.convert(ONE, fromCurrency, EUR));
    }

    @ParameterizedTest
    @NullSource
    void convert_null_toCurrency(Currency toCurrency) {
        assertThrows(IllegalArgumentException.class,
            () -> sut.convert(ONE, USD, toCurrency));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "BHD", // 3 fraction digits
        "XXX" // undefined fraction digits
    })
    void convert_unsupported_fraction_digits_toCurrency(String toCurrencyCode) {
        Currency toCurrency = getCurrency(toCurrencyCode);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> sut.convert(ONE, USD, toCurrency));

        assertEquals("Target currency must have 0 or 2 fraction digits", exception.getMessage());
        verifyNoInteractions(ratesServiceConnector);
    }

    @ParameterizedTest
    @ValueSource(strings = {"1.23", "0"})
    void convert_same_currency_bypass_convert(String value) {
        BigDecimal amount = new BigDecimal(value);

        BigDecimal convertedAmount = sut.convert(amount, EUR, EUR);

        assertSame(amount, convertedAmount);

        verifyNoInteractions(ratesServiceConnector);
    }

    @ParameterizedTest
    @CsvSource({
        "USD, EUR, 0.00, 0.00", // 2 -> 2 fraction digits
        "JPY, EUR, 0, 0.00",    // 0 -> 2 fraction digits
        "EUR, JPY, 0.00, 0"     // 2 -> 0 fraction digits
    })
    void convert_zero_amount_uses_toCurrency_fraction_digits(String fromCurrencyCode,
                                                             String toCurrencyCode,
                                                             String amount,
                                                             String expectedConvertedAmount) {
        BigDecimal convertedAmount = sut.convert(new BigDecimal(amount),
            getCurrency(fromCurrencyCode), getCurrency((toCurrencyCode)));

        assertEquals(new BigDecimal(expectedConvertedAmount), convertedAmount);

        verifyNoInteractions(ratesServiceConnector);
    }

    @ParameterizedTest
    @CsvSource({
        "USD, EUR, 1.00, 1.23, 1.23",   // 2 -> 2 fraction digits
        "JPY, EUR, 0.01, 123, 1.23",    // 0 -> 2 fraction digits
        "EUR, JPY, 100.00, 1.23, 123"   // 2 -> 0 fraction digits
    })
    void convert_positive_amount_uses_toCurrency_fraction_digits(String fromCurrencyCode,
                                                                 String toCurrencyCode,
                                                                 String exchangeRate,
                                                                 String amount,
                                                                 String expectedConvertedAmount) {
        Currency fromCurrency = getCurrency(fromCurrencyCode);
        Currency toCurrency = getCurrency(toCurrencyCode);

        when(ratesServiceConnector.getExchangeRate(fromCurrency, toCurrency)).thenReturn(new BigDecimal(exchangeRate));

        BigDecimal convertedAmount = sut.convert(new BigDecimal(amount), fromCurrency, toCurrency);

        assertEquals(new BigDecimal(expectedConvertedAmount), convertedAmount);

        verify(ratesServiceConnector).getExchangeRate(fromCurrency, toCurrency);
    }

    @ParameterizedTest
    @CsvSource({
        "1.00, 0.825, 0.82",
        "1.00, 0.835, 0.84"
    })
    void convert_uses_half_even_rounding(String exchangeRate, String amount, String expectedConvertedAmount) {
        when(ratesServiceConnector.getExchangeRate(USD, EUR)).thenReturn(new BigDecimal(exchangeRate));

        BigDecimal convertedAmount = sut.convert(new BigDecimal(amount), USD, EUR);

        assertEquals(new BigDecimal(expectedConvertedAmount), convertedAmount);

        verify(ratesServiceConnector).getExchangeRate(USD, EUR);
    }

    @Test
    void convert_not_ok_ratesService_error() {
        when(ratesServiceConnector.getExchangeRate(any(Currency.class), any(Currency.class)))
            .thenThrow(new ConnectorRuntimeException("ConnectorRuntimeException", new Exception()));

        assertThrows(ConnectorRuntimeException.class,
            () -> sut.convert(ONE, USD, EUR));
    }

}
