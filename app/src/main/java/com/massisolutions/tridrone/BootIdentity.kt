package com.massisolutions.tridrone

import android.content.Context
import android.provider.Settings
import java.io.File

/**
 * Identifies the current Android boot, so office processing can tell whether two monotonic
 * timestamps (elapsed_realtime_ns) belong to the same clock. The monotonic clock restarts at
 * every boot; the ID changes with it.
 *
 * Source order: the Linux kernel boot UUID, then Android's documented boot counter. When
 * neither can be read, the ID is empty and the source says UNAVAILABLE; processing then treats
 * the recording as having no boot ID rather than inventing one.
 */
object BootIdentity {
    data class Value(val id: String, val source: String)

    const val KERNEL_PATH = "/proc/sys/kernel/random/boot_id"
    private val UUID = Regex("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")

    @Volatile private var cached: Value? = null

    /** The ID cannot change while this process runs, so it is read once. */
    fun get(context: Context): Value = cached ?: read(context).also { cached = it }

    private fun read(context: Context): Value {
        val kernel = try { File(KERNEL_PATH).readText() } catch (_: Exception) { null }
        val count = try {
            Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT)
        } catch (_: Exception) { null }
        return fromSources(kernel, count)
    }

    /** Pure selection logic, unit-tested on the JVM. */
    fun fromSources(kernelText: String?, bootCount: Int?): Value {
        val kernel = kernelText?.trim()?.lowercase()
        return when {
            kernel != null && UUID.matches(kernel) -> Value(kernel, "KERNEL_BOOT_ID")
            bootCount != null && bootCount >= 0 -> Value("boot_count:$bootCount", "SETTINGS_GLOBAL_BOOT_COUNT")
            else -> Value("", "UNAVAILABLE")
        }
    }
}
