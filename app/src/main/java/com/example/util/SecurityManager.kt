package com.example.util

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.view.WindowManager
import java.security.MessageDigest

object SecurityManager {

    private const val PREFS_NAME = "my_diary_security_prefs"
    private const val KEY_PIN_HASH = "pin_hash"
    private const val KEY_DECOY_PIN_HASH = "decoy_pin_hash"
    private const val KEY_SECURITY_ENABLED = "security_enabled"
    private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
    private const val KEY_FLAG_SECURE = "flag_secure_enabled"
    private const val KEY_HIDDEN_DIARY_ENABLED = "hidden_diary_enabled"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private fun hashPin(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(pin.toByteArray())
        return hash.joinToString("") { "%02x".format(it) }
    }

    fun isSecurityEnabled(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_SECURITY_ENABLED, false)
    }

    fun setSecurityEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_SECURITY_ENABLED, enabled).apply()
    }

    fun setPin(context: Context, pin: String) {
        val hashed = hashPin(pin)
        getPrefs(context).edit()
            .putString(KEY_PIN_HASH, hashed)
            .putBoolean(KEY_SECURITY_ENABLED, true)
            .apply()
    }

    fun verifyPin(context: Context, inputPin: String): PinVerifyResult {
        val prefs = getPrefs(context)
        val storedHash = prefs.getString(KEY_PIN_HASH, "") ?: ""
        val decoyHash = prefs.getString(KEY_DECOY_PIN_HASH, "") ?: ""
        val inputHash = hashPin(inputPin)

        if (storedHash.isNotEmpty() && inputHash == storedHash) {
            return PinVerifyResult.MAIN_ACCESS
        }
        if (decoyHash.isNotEmpty() && inputHash == decoyHash) {
            return PinVerifyResult.DECOY_ACCESS
        }
        return PinVerifyResult.INVALID
    }

    fun setDecoyPin(context: Context, decoyPin: String) {
        val hashed = hashPin(decoyPin)
        getPrefs(context).edit().putString(KEY_DECOY_PIN_HASH, hashed).apply()
    }

    fun isBiometricEnabled(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_BIOMETRIC_ENABLED, false)
    }

    fun setBiometricEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).apply()
    }

    fun isFlagSecureEnabled(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_FLAG_SECURE, false)
    }

    fun setFlagSecureEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_FLAG_SECURE, enabled).apply()
    }

    fun applyWindowSecurity(activity: Activity) {
        if (isFlagSecureEnabled(activity)) {
            activity.window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
        } else {
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }
}

enum class PinVerifyResult {
    MAIN_ACCESS,
    DECOY_ACCESS,
    INVALID
}
