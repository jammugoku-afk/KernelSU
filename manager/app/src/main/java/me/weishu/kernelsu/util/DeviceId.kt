package me.weishu.kernelsu.util

import android.content.Context
import android.os.Build
import android.provider.Settings
import java.security.MessageDigest
import java.util.UUID

object DeviceId {
    private const val PREFS = "ksu_device_id"
    private const val KEY_UUID = "stored_uuid"

    fun get(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val storedUuid = prefs.getString(KEY_UUID, null) ?: UUID.randomUUID().toString().also {
            prefs.edit().putString(KEY_UUID, it).apply()
        }
        val androidId = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: ""
        val raw = buildString {
            append(androidId)
            append('|')
            append(storedUuid)
            append('|')
            append(Build.MODEL)
        }
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(raw.toByteArray())
        return hash.joinToString("") { "%02x".format(it) }.take(32)
    }
}
