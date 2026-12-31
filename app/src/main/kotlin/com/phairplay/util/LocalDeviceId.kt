package com.phairplay.util

import java.security.SecureRandom

/**
 * LocalDeviceId — makes a random MAC-style address for a receiver.
 *
 * WHY: Android withholds the hardware address, and AirPlay senders need a unique `deviceid`.
 *
 * Example:
 *   LocalDeviceId.generate()   // "02:1f:9a:40:c3:7e"
 */
internal object LocalDeviceId {
    private const val LOCALLY_ADMINISTERED = 0x02
    private const val MULTICAST = 0x01

    fun generate(random: java.util.Random = SecureRandom()): String {
        val bytes = ByteArray(6).also(random::nextBytes)
        bytes[0] = ((bytes[0].toInt() or LOCALLY_ADMINISTERED) and MULTICAST.inv()).toByte()
        return bytes.joinToString(":") { "%02x".format(java.util.Locale.ROOT, it) }
    }
}
