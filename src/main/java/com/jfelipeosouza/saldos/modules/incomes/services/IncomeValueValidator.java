package com.jfelipeosouza.saldos.modules.incomes.services;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.jfelipeosouza.saldos.errors.BadRequestException;

public final class IncomeValueValidator {

    private static final String VALUE_PATTERN = "^(0|[1-9][0-9]*)(\\.[0-9]{1,2})?$";
    private static final int MAX_LENGTH = 30;

    private IncomeValueValidator() {
    }

    public static BigDecimal parse(String value) {
        if (value == null || value.length() > MAX_LENGTH || !value.matches(VALUE_PATTERN)) {
            throw new BadRequestException(
                "value must be a non-negative decimal with a dot separator and at most two decimal places"
            );
        }
        return new BigDecimal(value);
    }

    public static String normalize(String value) {
        String normalized = parse(value).setScale(2, RoundingMode.UNNECESSARY).toPlainString();
        if (normalized.length() > MAX_LENGTH) {
            throw new BadRequestException("value is too large");
        }
        return normalized;
    }
}
