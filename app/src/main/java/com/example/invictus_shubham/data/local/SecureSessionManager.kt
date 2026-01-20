package com.example.invictus_shubham.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SecureSessionManager(context: Context) {
    private val prefs: SharedPreferences = try {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "secure_session",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    } catch (e: Exception) {
        context.getSharedPreferences("secure_session_fallback", Context.MODE_PRIVATE)
    }

    fun setCurrentUser(id: String, email: String, name: String) {
        prefs.edit()
            .putString("user_id", id)
            .putString("user_email", email)
            .putString("user_name", name)
            .apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    fun getUserId(): String? = prefs.getString("user_id", null)
    fun getUserEmail(): String? = prefs.getString("user_email", null)
    fun getUserName(): String? = prefs.getString("user_name", null)
}
