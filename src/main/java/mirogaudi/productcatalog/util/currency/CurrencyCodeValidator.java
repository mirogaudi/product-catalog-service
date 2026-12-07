package mirogaudi.productcatalog.util.currency;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Currency;
import java.util.regex.Pattern;

/**
 * Validates strings as three letter alphabetic ISO 4217 currency codes.
 * <p>
 * {@code null} values are considered valid.
 */
public class CurrencyCodeValidator implements ConstraintValidator<ValidCurrencyCode, String> {

    private static final Pattern CURRENCY_CODE_PATTERN = Pattern.compile("[A-Z]{3}");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        if (!CURRENCY_CODE_PATTERN.matcher(value).matches()) {
            return false;
        }

        try {
            Currency.getInstance(value);
            return true;
        } catch (IllegalArgumentException _) {
            return false;
        }
    }

}
