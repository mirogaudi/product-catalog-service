package mirogaudi.productcatalog.service.impl;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mirogaudi.productcatalog.connector.RatesServiceConnector;
import mirogaudi.productcatalog.service.CurrencyExchangeService;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CurrencyExchangeServiceImpl implements CurrencyExchangeService {

    private final RatesServiceConnector ratesServiceConnector;

    @Override
    public BigDecimal convert(@NonNull BigDecimal amount,
                              @NonNull Currency fromCurrency,
                              @NonNull Currency toCurrency) {
        LOG.debug("Converting amount {} from {} to {}...", amount, fromCurrency, toCurrency);

        Assert.isTrue(amount.signum() > -1, "Amount must be positive or zero");

        int toCurrencyDefaultFractionDigits = toCurrency.getDefaultFractionDigits();
        Assert.isTrue(List.of(0, 2).contains(toCurrencyDefaultFractionDigits),
            "Target currency must have 0 or 2 fraction digits");

        // same 'from' and 'to' currency, do not convert
        if (fromCurrency.equals(toCurrency)) {
            return amount;
        }

        // zero amount, adjust fraction digits
        if (amount.signum() == 0) {
            return amount.setScale(toCurrencyDefaultFractionDigits, RoundingMode.UNNECESSARY);
        }

        // convert price using exchange rate
        return amount
            .multiply(ratesServiceConnector.getExchangeRate(fromCurrency, toCurrency))
            .setScale(toCurrencyDefaultFractionDigits, RoundingMode.HALF_EVEN);
    }

}
