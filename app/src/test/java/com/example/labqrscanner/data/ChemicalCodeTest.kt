package com.example.labqrscanner.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChemicalCodeTest {

    @Test
    fun integerCodesAreValidAndNeedBatch() {
        listOf("1", "42", "999", "9999", "0042").forEach {
            assertTrue(it, ChemicalCode.isValid(it))
            assertTrue(it, ChemicalCode.needsBatch(it))
        }
    }

    @Test
    fun zeroAndLongNumbersAreNotValid() {
        listOf("0", "0000", "10000", "123456").forEach {
            assertFalse(it, ChemicalCode.isValid(it))
            assertFalse(it, ChemicalCode.needsBatch(it))
        }
    }

    @Test
    fun gaCodesEndingBelow1900NeedBatch() {
        listOf("GA99381849", "GA9ABCD1899", "ga9xyz10000", "GA0001", "GA12340042").forEach {
            assertTrue(it, ChemicalCode.isValid(it))
            assertTrue(it, ChemicalCode.needsBatch(it))
        }
    }

    @Test
    fun otherAlphanumericCodesAreValidWithoutBatch() {
        listOf(
            "GA9ABCD1900", "GA9001YQV2243", "GA99389999", // GA, but last four >= 1900
            "GA9ABCD184X", "GA123",                        // GA, but no four trailing digits
            "X1849", "AGA1849", "ABC",                     // do not start with GA
        ).forEach {
            assertTrue(it, ChemicalCode.isValid(it))
            assertFalse(it, ChemicalCode.needsBatch(it))
        }
    }

    @Test
    fun otherContentIsNotValid() {
        listOf("", "GA9-1900", "AB 12", "ÄB12").forEach {
            assertFalse(it, ChemicalCode.isValid(it))
        }
    }
}
