package com.v2ray.ang.handler

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

class SubscriptionDeviceHeadersTest {

    @Test
    fun sendsTheSameDeviceHeadersAsHappAndIncy() {
        assertEquals(
            mapOf(
                "x-hwid" to "a1b2c3d4e5f60718",
                "x-device-os" to "Android",
                "x-ver-os" to "15",
                "x-device-model" to "Pixel 9"
            ),
            SubscriptionDeviceHeaders.build("a1b2c3d4e5f60718", "15", "Pixel 9")
        )
    }

    @Test
    fun leavesOutBlankValuesButAlwaysNamesTheOs() {
        val headers = SubscriptionDeviceHeaders.build(null, "  ", "")
        assertEquals(mapOf("x-device-os" to "Android"), headers)
        assertFalse(headers.containsKey("x-hwid"))
    }

    @Test
    fun keepsOnlyPrintableAsciiSoOkHttpAcceptsTheHeader() {
        val headers = SubscriptionDeviceHeaders.build(" id\n42 ", "14", "Телефон X1")
        assertEquals("id42", headers["x-hwid"])
        assertEquals("X1", headers["x-device-model"])
    }
}
