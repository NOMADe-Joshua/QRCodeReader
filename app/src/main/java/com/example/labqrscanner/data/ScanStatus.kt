package com.example.labqrscanner.data

/**
 * [label] is the full name shown on the status buttons and in the export; [shortLabel]
 * fits the narrow summary tiles and the chips in the list.
 *
 * Records saved before Opened and Moved were split carry OPENED together with a
 * location: they were stored under the old combined "Opened/Moved" status.
 */
enum class ScanStatus(val label: String, val shortLabel: String = label) {
    /** The bottle was opened; the record's date is the opening date. No location. */
    OPENED("Opened"),

    /** The bottle went to another place; the location QR code is scanned with it. */
    MOVED("Moved to", shortLabel = "Moved"),
    TRASH("Trash"),
    USED("Used in experiment (ELN)", shortLabel = "Used"),

    /** Set automatically in inventory mode; never offered in the daily status picker. */
    INVENTORY("Inventory");

    companion object {
        /** The statuses the daily mode works with. */
        val daily: List<ScanStatus> = listOf(OPENED, MOVED, TRASH, USED)
    }
}
