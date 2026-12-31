package com.salmon.test.framework.helpers.utils;

import com.salmon.test.enums.PermittedCharacters;
import org.testng.annotations.Test;

import java.time.LocalDate;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertThrows;
import static org.testng.Assert.assertTrue;

public class RandomGeneratorTest {

    @Test
    public void randomAdultBirthDateIsWithinTheDocumentedAgeRange() {
        LocalDate today = LocalDate.now();
        LocalDate birthDate = RandomGenerator.randomAdultsDOB();

        assertFalse(birthDate.isAfter(today.minusYears(18)));
        assertTrue(birthDate.isAfter(today.minusYears(51)));
    }

    @Test
    public void randomCharacterSelectionRejectsMissingCharacterSet() {
        assertThrows(IllegalArgumentException.class, () -> RandomGenerator.random(8, null));
    }

    @Test
    public void dateFormattingUsesTheJdkFormatter() {
        assertEquals(RandomGenerator.formatDate(LocalDate.of(2026, 12, 31), "yyyy-MM-dd"), "2026-12-31");
    }
}
