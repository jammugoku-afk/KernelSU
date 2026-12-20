package me.weishu.kernelsu.util

import android.content.Context
import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

object LicenseManager {
    private const val SECRET = "ff10324ac3038d42048bb9ba8935debc"
    private const val PREFS = "ksu_license"
    private const val KEY_ACTIVATED_UNTIL = "activated_until"

    sealed class Result {
        data class Valid(val expiry: Long) : Result()
        data class Invalid(val reason: String) : Result()
    }

    fun verify(context: Context, input: String): Result {
        return try {
            val decoded = Base64.decode(input.trim(), Base64.DEFAULT)
            val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
            cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(SECRET.toByteArray(), "AES"))
            val plain = String(cipher.doFinal(decoded))
            val parts = plain.split("|")
            if (parts.size != 2) return Result.Invalid("bad format")
            val deviceInKey = parts[0]
            val expiry = parts[1].toLongOrNull() ?: return Result.Invalid("bad expiry")
            if (deviceInKey != DeviceId.get(context)) return Result.Invalid("wrong device")
            if (System.currentTimeMillis() > expiry) return Result.Invalid("expired")
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putLong(KEY_ACTIVATED_UNTIL, expiry).apply()
            Result.Valid(expiry)
        } catch (e: Exception) {
            Result.Invalid("decrypt failed")
        }
    }

    fun isActivated(context: Context): Boolean {
        val expiry = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getLong(KEY_ACTIVATED_UNTIL, 0L)
        return expiry > System.currentTimeMillis()
    }
}
