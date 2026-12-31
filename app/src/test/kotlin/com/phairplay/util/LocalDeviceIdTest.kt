package com.phairplay.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests the address Hearth advertises when Android withholds the real one. */
class LocalDeviceIdTest {

    @Test
    fun `generated ids are unicast, locally administered and distinct`() {
        val ids = List(200) { LocalDeviceId.generate() }
        ids.forEach { id ->
            assertTrue("Unexpected format: $id", id.matches(Regex("([0-9a-f]{2}:){5}[0-9a-f]{2}")))
            assertEquals("Wrong address type: $id", 0x02, id.substring(0, 2).toInt(16) and 0x03)
        }
        assertEquals(ids.size, ids.toSet().size)
    }
}
