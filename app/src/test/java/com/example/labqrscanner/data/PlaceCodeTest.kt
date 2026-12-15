package com.example.labqrscanner.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaceCodeTest {

    @Test
    fun gcortCodesArePlaces() {
        listOf("GCORT0009154", "GCORT1", "GCORTA12B", "gcort0009154").forEach {
            assertTrue(it, PlaceCode.isValid(it))
        }
    }

    @Test
    fun otherCodesAreNotPlaces() {
        listOf(
            "GT00038372", "GA99381849", "1234",  // bottle codes
            "GCORT",                              // nothing after the prefix
            "XGCORT0009154", "GCOR0009154",       // prefix not at the start / incomplete
            "GCORT-0009154", "GCORT 0009154", "", // not alphanumeric
        ).forEach {
            assertFalse(it, PlaceCode.isValid(it))
        }
    }
}
