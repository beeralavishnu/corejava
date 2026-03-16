package com.iispl.utility;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public final class AmountUtil {

    private AmountUtil() {}

    // Formats as 10,000.00
    public static String format(BigDecimal amount) {
        if (amount == null) return "RS 0.00";
        NumberFormat nf = NumberFormat.getNumberInstance(new Locale("en", "IN"));
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return "RS " + nf.format(amount);
    }
}