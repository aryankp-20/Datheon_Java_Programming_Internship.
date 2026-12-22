import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Helper methods for money values.
 * BigDecimal is used because double cannot store values such as 0.10 exactly.
 */
public final class Money {

    /** Largest amount accepted in a single operation. */
    public static final BigDecimal MAX_AMOUNT = new BigDecimal("10000000.00");

    private Money() {
        // Utility class: no objects are needed.
    }

    /** Converts a value to exactly two decimal places. */
    public static BigDecimal of(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    /** Formats a value for display, for example "Rs. 12,500.00". */
    public static String format(BigDecimal value) {
        DecimalFormat formatter =
                new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));
        String sign = value.signum() < 0 ? "-" : "";
        return sign + "Rs. " + formatter.format(value.abs());
    }

    /**
     * Converts typed text into a number. Only plain digits with an optional
     * minus sign and at most two decimal places are accepted.
     * Whether the number is allowed (positive, within limits) is checked separately.
     */
    public static BigDecimal parse(String text) {
        if (text == null || !text.trim().matches("-?\\d{1,12}(\\.\\d{1,2})?")) {
            throw new IllegalArgumentException(
                    "Enter a number such as 500 or 500.50 (no commas or symbols).");
        }
        return of(new BigDecimal(text.trim()));
    }

    /** Checks that an amount is positive, has at most two decimals and is not too large. */
    public static BigDecimal requireValidAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Amount cannot have more than two decimal places.");
        }
        if (amount.compareTo(MAX_AMOUNT) > 0) {
            throw new IllegalArgumentException(
                    "Amount cannot exceed " + format(MAX_AMOUNT) + " per operation.");
        }
        return of(amount);
    }
}
