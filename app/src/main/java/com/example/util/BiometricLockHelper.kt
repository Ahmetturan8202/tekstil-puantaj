package com.example.util

import android.content.Context
import android.content.SharedPreferences
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

/**
 * KVKK uyumu için biyometrik / cihaz PIN kilit yardımcısı ve güvenlik tercihleri.
 */
object BiometricLockHelper {
    private const val PREFS_NAME = "tekstil_puantaj_security_prefs"
    private const val KEY_APP_LOCK_ENABLED = "app_lock_enabled"
    private const val KEY_KVKK_ACCEPTED = "kvkk_accepted"
    private const val KEY_KVKK_ACCEPTED_AT = "kvkk_accepted_at"

    const val LOCK_TIMEOUT_MS = 30_000L

    private fun prefs(context: Context): SharedPreferences {
        return context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun isAppLockEnabled(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_APP_LOCK_ENABLED, false)
    }

    fun setAppLockEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_APP_LOCK_ENABLED, enabled).apply()
    }

    fun isKvkkAccepted(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_KVKK_ACCEPTED, false)
    }

    fun getKvkkAcceptedAt(context: Context): Long {
        return prefs(context).getLong(KEY_KVKK_ACCEPTED_AT, 0L)
    }

    fun acceptKvkk(context: Context): Long {
        val now = System.currentTimeMillis()
        prefs(context).edit()
            .putBoolean(KEY_KVKK_ACCEPTED, true)
            .putLong(KEY_KVKK_ACCEPTED_AT, now)
            .apply()
        return now
    }

    fun canAuthenticate(context: Context): Boolean {
        val biometricManager = BiometricManager.from(context)
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_WEAK or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        return biometricManager.canAuthenticate(authenticators) == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun authenticate(
        activity: FragmentActivity,
        title: String = "Uygulama Kilidi",
        subtitle: String = "Personel ve özlük verilerine erişmek için doğrulayın",
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(activity)
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_WEAK or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            .build()

        val biometricPrompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    onError(errString.toString())
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    onError("Doğrulama eşleşmedi. Tekrar deneyin.")
                }
            }
        )

        biometricPrompt.authenticate(promptInfo)
    }
}
