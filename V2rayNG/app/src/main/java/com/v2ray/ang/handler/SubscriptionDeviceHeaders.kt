package com.v2ray.ang.handler

import android.os.Build
import android.provider.Settings
import com.v2ray.ang.AngApplication
import com.v2ray.ang.AppConfig
import com.v2ray.ang.util.LogUtil

/**
 * Device headers sent with every subscription request, the same ones Happ and INCY send.
 *
 * Panels with a per-device limit (for example Remnawave HWID) refuse clients that do not identify
 * the device and answer with a placeholder profile ("use another app") instead of the servers.
 * The device ID is Android's per-app ID, so it stays the same across reinstalls of this app.
 */
object SubscriptionDeviceHeaders {
    const val HEADER_HWID = "x-hwid"
    const val HEADER_DEVICE_OS = "x-device-os"
    const val HEADER_OS_VERSION = "x-ver-os"
    const val HEADER_DEVICE_MODEL = "x-device-model"
    const val DEVICE_OS_ANDROID = "Android"

    /** Headers for this phone. */
    fun current(): Map<String, String> = build(deviceId(), Build.VERSION.RELEASE, Build.MODEL)

    /**
     * Builds the headers from raw values. Blank values are left out, and values are reduced to
     * printable ASCII because HTTP header values may not hold anything else.
     */
    fun build(hwid: String?, osVersion: String?, model: String?): Map<String, String> = buildMap {
        hwid.toHeaderValue()?.let { put(HEADER_HWID, it) }
        put(HEADER_DEVICE_OS, DEVICE_OS_ANDROID)
        osVersion.toHeaderValue()?.let { put(HEADER_OS_VERSION, it) }
        model.toHeaderValue()?.let { put(HEADER_DEVICE_MODEL, it) }
    }

    private fun String?.toHeaderValue(): String? =
        this?.filter { it in ' '..'~' }?.trim()?.takeIf { it.isNotEmpty() }

    private fun deviceId(): String? = try {
        Settings.Secure.getString(AngApplication.application.contentResolver, Settings.Secure.ANDROID_ID)
    } catch (e: Exception) {
        LogUtil.e(AppConfig.TAG, "Subscription headers: failed to read the device ID", e)
        null
    }
}
