package mirogaudi.productcatalog.domain;

import lombok.NonNull;
import org.springframework.util.Assert;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.List;

/**
 * Monetary amount paired with its currency.
 * Accepts amounts having at most default number of fraction digits of corresponding currency
 * Accepts currencies with 0 (f.e. JPY) or 2 (f.e. USD) default fraction digits
 */
public record MoneyValue(@NonNull BigDecimal amount,
                         @NonNull Currency currency) {

    public MoneyValue {
        int defaultFractionDigits = currency.getDefaultFractionDigits();

        Assert.isTrue(List.of(0, 2).contains(defaultFractionDigits),
            "Currency must have 0 or 2 fraction digits");

        Assert.isTrue(amount.signum() > -1,
            "Amount must be positive or zero");

        Assert.isTrue(amount.stripTrailingZeros().scale() <= defaultFractionDigits,
            "Amount must have at most %d fraction digits for currency '%s'"
                .formatted(defaultFractionDigits, currency));

        amount = amount.setScale(defaultFractionDigits, RoundingMode.UNNECESSARY);
    }
}
