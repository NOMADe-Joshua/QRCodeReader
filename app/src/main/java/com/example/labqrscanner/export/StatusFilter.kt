package com.example.labqrscanner.export

import com.example.labqrscanner.data.ScanRecord
import com.example.labqrscanner.data.ScanStatus

/**
 * Narrows an export to a subset of statuses. [ALL] is the daily export when it is
 * not split; [splitChoices] are the options offered once the user does split, so
 * "all" is not offered a second time there. [INVENTORY] is the inventory export.
 */
enum class StatusFilter(
    val label: String,
    val description: String,
    val fileSuffix: String,
    val statuses: Set<ScanStatus>
) {
    ALL(
        label = "All records",
        description = "Opened, Moved to, Trash and Used in experiment (ELN)",
        fileSuffix = "all",
        statuses = ScanStatus.daily.toSet()
    ),
    OPENED_AND_TRASH(
        label = "Opened, Moved to & Trash only",
        description = "Everything except bottles used in experiments",
        fileSuffix = "opened-trash",
        statuses = setOf(ScanStatus.OPENED, ScanStatus.MOVED, ScanStatus.TRASH)
    ),
    USED(
        label = "Used in experiment (ELN) only",
        description = "Only bottles marked as used in an experiment (ELN)",
        fileSuffix = "used",
        statuses = setOf(ScanStatus.USED)
    ),
    INVENTORY(
        label = "Inventory",
        description = "Inventory scans",
        fileSuffix = "inventory",
        statuses = setOf(ScanStatus.INVENTORY)
    );

    fun filter(records: List<ScanRecord>): List<ScanRecord> =
        records.filter { it.status in statuses }

    companion object {
        val splitChoices: List<StatusFilter> = listOf(OPENED_AND_TRASH, USED)
    }
}
