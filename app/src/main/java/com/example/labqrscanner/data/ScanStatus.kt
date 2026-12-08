package com.example.labqrscanner.data

enum class ScanStatus(val label: String) {
    OPENED("Opened/Moved"),
    TRASH("Trash"),
    USED("Used"),

    /** Set automatically in inventory mode; never offered in the daily status picker. */
    INVENTORY("Inventory");

    companion object {
        /** The statuses the daily mode works with. */
        val daily: List<ScanStatus> = listOf(OPENED, TRASH, USED)
    }
}
