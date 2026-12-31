package com.phairplay.airplay.handshake

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PlistCodecTest {

    @Test
    fun encodesBinaryPlistMagic() {
        val bytes = PlistCodec.encode(mapOf("name" to "Hearth"))
        assertEquals("bplist00", String(bytes.copyOf(8), Charsets.US_ASCII))
    }

    @Test
    fun roundTripsScalarTypes() {
        val map = mapOf(
            "name" to "Hearth",
            "count" to 7L,
            "enabled" to true,
            "features" to 0x1E5A7FFFF7L
        )
        val decoded = PlistCodec.decode(PlistCodec.encode(map))
        assertEquals("Hearth", decoded["name"])
        assertEquals(7L, decoded["count"])
        assertEquals(true, decoded["enabled"])
        assertEquals(0x1E5A7FFFF7L, decoded["features"])
    }

    @Test
    fun roundTripsBinaryData() {
        val key = ByteArray(16) { it.toByte() }
        val decoded = PlistCodec.decode(PlistCodec.encode(mapOf("ekey" to key)))
        assertTrue(decoded["ekey"] is ByteArray)
        assertArrayEquals(key, decoded["ekey"] as ByteArray)
    }

    @Test
    fun roundTripsNestedListsAndMaps() {
        val map = mapOf(
            "streams" to listOf(
                mapOf("type" to 110L, "dataPort" to 50000L)
            )
        )
        val decoded = PlistCodec.decode(PlistCodec.encode(map))
        @Suppress("UNCHECKED_CAST")
        val streams = decoded["streams"] as List<Map<String, Any?>>
        assertEquals(110L, streams[0]["type"])
        assertEquals(50000L, streams[0]["dataPort"])
    }

    /** WHY: a StackOverflowError is not an Exception, so it would end the request thread. */
    @Test
    fun `a deeply nested body is refused as bad input`() {
        assertThrows(IllegalArgumentException::class.java) { PlistCodec.decode(nestedArrays(depth = 60_000)) }
    }

    @Test
    fun `malformed and oversized bodies are refused as bad input`() {
        assertThrows(IllegalArgumentException::class.java) { PlistCodec.decode("bplist00".toByteArray()) }
        assertThrows(IllegalArgumentException::class.java) { PlistCodec.decode(ByteArray(PlistCodec.MAX_BYTES + 1)) }
    }

    /** A binary plist of arrays inside arrays: about 420 kB, well inside the request size limit. */
    private fun nestedArrays(depth: Int): ByteArray {
        val header = "bplist00".toByteArray(Charsets.US_ASCII)
        val objects = java.nio.ByteBuffer.allocate(depth * 4 + 1)
        val offsets = java.nio.ByteBuffer.allocate((depth + 1) * 3)
        for (index in 0..depth) {
            val offset = header.size + objects.position()
            offsets.put((offset shr 16).toByte()).put((offset shr 8).toByte()).put(offset.toByte())
            if (index == depth) {
                objects.put(0x09) // true
            } else {
                val child = index + 1
                objects.put(0xA1.toByte()).put((child shr 16).toByte()).put((child shr 8).toByte()).put(child.toByte())
            }
        }
        val trailer = java.nio.ByteBuffer.allocate(32).put(ByteArray(6)).put(3).put(3)
            .putLong(depth + 1L).putLong(0L).putLong((header.size + objects.capacity()).toLong())
        return header + objects.array() + offsets.array() + trailer.array()
    }
}
