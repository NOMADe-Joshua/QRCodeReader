package com.example.labqrscanner.data

/**
 * The two kinds of chemical (bottle) QR codes:
 *
 * - integer codes: plain numbers 1 to 9999
 * - alphanumeric codes: letters and digits, with at least one letter
 *
 * Anything else, e.g. a five-digit number, is not a chemical code.
 */
object ChemicalCode {

    private val INTEGER_CODE = Regex("^[0-9]{1,4}$")
    private val ALPHANUMERIC_CODE = Regex("^[A-Za-z0-9]*[A-Za-z][A-Za-z0-9]*$")

    private fun isInteger(code: String): Boolean =
        INTEGER_CODE.matches(code) && code.toInt() >= 1

    private fun isAlphanumeric(code: String): Boolean = ALPHANUMERIC_CODE.matches(code)

    fun isValid(code: String): Boolean = isInteger(code) || isAlphanumeric(code)

    /**
     * Whether a company-internal batch / lot number has to be typed in during
     * inventory, because the code itself does not identify the batch: every integer
     * code, and alphanumeric codes ending in 1900 (e.g. GA9…1900). Only the last four
     * characters are checked, since the length of the rest is not fixed.
     */
    fun needsBatch(code: String): Boolean =
        isInteger(code) || (isAlphanumeric(code) && code.endsWith("1900"))
}
