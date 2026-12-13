package com.example.labqrscanner.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InventoryDuplicatesTest {

    private fun record(id: Long, code: String, status: ScanStatus, place: String = "") = ScanRecord(
        id = id,
        dateDisplay = "12.12.2026",
        dateIso = "2026-12-12",
        time = "10:00:00",
        uniqueId = code,
        status = status,
        location = place
    )

    @Test
    fun unknownBottleIsNotADuplicate() {
        val records = listOf(record(1, "GA1", ScanStatus.INVENTORY, "A"))
        assertNull(InventoryDuplicates.find(records, "GA2"))
    }

    @Test
    fun dailyScansDoNotCount() {
        val records = listOf(record(1, "GA1", ScanStatus.OPENED, "A"))
        assertNull(InventoryDuplicates.find(records, "GA1"))
    }

    @Test
    fun newestInventoryRecordIsReturnedIgnoringCase() {
        val records = listOf(
            record(3, "ga1", ScanStatus.INVENTORY, "B"),
            record(1, "GA1", ScanStatus.INVENTORY, "A")
        )
        assertEquals(3L, InventoryDuplicates.find(records, "GA1")?.id)
    }

    @Test
    fun warningTellsSameFromOtherPlace() {
        val previous = record(1, "GA1", ScanStatus.INVENTORY, "Glovebox A")
        assertTrue(InventoryDuplicates.warning(previous, "Glovebox A").contains("this place"))
        assertTrue(InventoryDuplicates.warning(previous, "Glovebox B").contains("Glovebox A"))
    }
}
