package com.example.elysium.data

import android.content.Context

object AuthPreferences {
    private const val PREFS_NAME = "elysium_auth"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_EMAIL = "email"
    private const val KEY_PROFILE_COMPLETED = "profile_completed"

    fun saveUser(context: Context, userId: Long, email: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putLong(KEY_USER_ID, userId)
            .putString(KEY_EMAIL, email)
            // При смене/новом пользователе сбрасываем локальный флаг,
            // дальше ThirdActivity поднимет его снова по данным с сервера.
            .putBoolean(KEY_PROFILE_COMPLETED, false)
            .apply()
    }

    fun setProfileCompleted(context: Context, completed: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_PROFILE_COMPLETED, completed)
            .apply()
    }

    fun isProfileCompleted(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_PROFILE_COMPLETED, false)
    }

    fun getUserId(context: Context): Long? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY_USER_ID)) return null
        val id = prefs.getLong(KEY_USER_ID, -1L)
        return if (id < 0) null else id
    }

    fun getEmail(context: Context): String? {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_EMAIL, null)
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().clear().apply()
    }
}
