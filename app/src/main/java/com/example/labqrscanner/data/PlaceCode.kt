package com.example.labqrscanner.data

/**
 * Place (location) QR codes: alphanumeric, starting with GCORT and followed by at
 * least one more letter or digit, e.g. GCORT0009154. Anything else, e.g. a bottle
 * code such as GT00038372, is not a place.
 */
object PlaceCode {

    private val PLACE_CODE = Regex("^GCORT[A-Za-z0-9]+$", RegexOption.IGNORE_CASE)

    fun isValid(code: String): Boolean = PLACE_CODE.matches(code)
}
