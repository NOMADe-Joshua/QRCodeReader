package com.example.labqrscanner.update

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckerTest {

    @Test
    fun newerVersionsAreDetected() {
        assertTrue(UpdateChecker.isNewer("1.5", "1.4"))
        assertTrue(UpdateChecker.isNewer("v1.10", "1.9"))
        assertTrue(UpdateChecker.isNewer("2.0", "1.99"))
        assertTrue(UpdateChecker.isNewer("1.4.1", "1.4"))
    }

    @Test
    fun sameOrOlderVersionsAreNotNewer() {
        assertFalse(UpdateChecker.isNewer("1.4", "1.4"))
        assertFalse(UpdateChecker.isNewer("v1.4", "1.4.0"))
        assertFalse(UpdateChecker.isNewer("1.3", "1.4"))
        assertFalse(UpdateChecker.isNewer("1.9", "1.10"))
    }
}
