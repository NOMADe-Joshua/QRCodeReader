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
    fun alphanumericCodesEndingIn1900NeedBatch() {
        listOf("GA9ABCD1900", "GA9001YQV1900", "ga9xyz11900", "X1900").forEach {
            assertTrue(it, ChemicalCode.isValid(it))
            assertTrue(it, ChemicalCode.needsBatch(it))
        }
    }

    @Test
    fun otherAlphanumericCodesAreValidWithoutBatch() {
        listOf("GA9001YQV2243", "GA9ABCD19001", "ABC").forEach {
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
