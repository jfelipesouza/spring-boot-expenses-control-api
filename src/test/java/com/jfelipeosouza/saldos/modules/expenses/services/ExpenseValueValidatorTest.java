package com.jfelipeosouza.saldos.modules.expenses.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.jfelipeosouza.saldos.errors.BadRequestException;

class ExpenseValueValidatorTest {

    @Test
    void acceptsPositiveDecimalValuesWithAtMostTwoFractionalDigits() {
        assertEquals(new BigDecimal("150.00"), ExpenseValueValidator.parsePositive("150.00"));
        assertEquals(new BigDecimal("0.99"), ExpenseValueValidator.parsePositive("0.99"));
        assertEquals("150.00", ExpenseValueValidator.normalize("150"));
        assertEquals("1.20", ExpenseValueValidator.normalize("1.2"));
    }

    @Test
    void rejectsZeroNegativeMalformedAndOverPrecisionValues() {
        assertThrows(BadRequestException.class, () -> ExpenseValueValidator.parsePositive("0"));
        assertThrows(BadRequestException.class, () -> ExpenseValueValidator.parsePositive("-1.00"));
        assertThrows(BadRequestException.class, () -> ExpenseValueValidator.parsePositive("1,000.00"));
        assertThrows(BadRequestException.class, () -> ExpenseValueValidator.parsePositive("1.001"));
    }
}
