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
     * code, and alphanumeric codes that start with GA and whose last four characters
     * are digits forming a number below 1900 (e.g. GA99381849). The length of the
     * part in between is not fixed.
     */
    fun needsBatch(code: String): Boolean =
        isInteger(code) || (isAlphanumeric(code) && isGaBelow1900(code))

    private val GA_TAIL = Regex("^[Gg][Aa][A-Za-z0-9]*([0-9]{4})$")

    private fun isGaBelow1900(code: String): Boolean {
        val tail = GA_TAIL.find(code)?.groupValues?.get(1) ?: return false
        return tail.toInt() < 1900
    }
}
