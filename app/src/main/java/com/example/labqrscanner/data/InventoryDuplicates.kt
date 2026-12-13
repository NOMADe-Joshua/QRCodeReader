package com.example.labqrscanner.data

/**
 * Finds a bottle that was already counted during inventory. Scanning it a second
 * time is either a slip or a sign that the same code sits on two containers, so the
 * user is asked before a second record is written.
 */
object InventoryDuplicates {

    /** The newest inventory record of [bottle], or null if it has not been counted. */
    fun find(records: List<ScanRecord>, bottle: String): ScanRecord? =
        records
            .filter { it.status == ScanStatus.INVENTORY && it.uniqueId.equals(bottle, ignoreCase = true) }
            .maxByOrNull { it.id }

    /** The text shown above the confirmation, naming where and when it was counted. */
    fun warning(previous: ScanRecord, newPlace: String): String {
        val whenScanned = "${previous.dateDisplay} ${previous.time}"
        return if (previous.location == newPlace) {
            "Already scanned at this place ($whenScanned). Saving adds a second record."
        } else {
            "Already scanned at another place: ${previous.location.ifBlank { "no place" }} " +
                "($whenScanned). Check that the code is not on two bottles."
        }
    }
}
