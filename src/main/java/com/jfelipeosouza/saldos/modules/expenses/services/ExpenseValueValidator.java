package com.jfelipeosouza.saldos.modules.expenses.services;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.jfelipeosouza.saldos.errors.BadRequestException;

public final class ExpenseValueValidator {

    private static final String VALUE_PATTERN = "^(0|[1-9][0-9]*)(\\.[0-9]{1,2})?$";

    private ExpenseValueValidator() {
    }

    public static BigDecimal parsePositive(String value) {
        if (value == null || !value.matches(VALUE_PATTERN)) {
            throw new BadRequestException("value must be a positive decimal with at most two decimal places");
        }
        BigDecimal amount = new BigDecimal(value);
        if (amount.signum() <= 0) {
            throw new BadRequestException("value must be greater than zero");
        }
        return amount;
    }

    public static String normalize(String value) {
        return parsePositive(value).setScale(2, RoundingMode.UNNECESSARY).toPlainString();
    }
}
