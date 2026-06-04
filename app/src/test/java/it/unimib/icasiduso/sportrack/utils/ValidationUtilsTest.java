package it.unimib.icasiduso.sportrack.utils;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ValidationUtilsTest {

    @Test
    public void isValidCalories_ValidRange_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidCalories(2000));
        assertTrue(ValidationUtils.isValidCalories(500));
        assertTrue(ValidationUtils.isValidCalories(4000));
    }

    @Test
    public void isValidCalories_BelowMinimum_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidCalories(499));
        assertFalse(ValidationUtils.isValidCalories(0));
        assertFalse(ValidationUtils.isValidCalories(-100));
    }

    @Test
    public void isValidCalories_AboveMaximum_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidCalories(4001));
        assertFalse(ValidationUtils.isValidCalories(5000));
    }
}
