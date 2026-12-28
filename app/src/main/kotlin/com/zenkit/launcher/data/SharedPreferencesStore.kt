package com.zenkit.launcher.data

import android.content.Context
import android.content.SharedPreferences

class SharedPreferencesStore(private val prefs: SharedPreferences) : KeyValueStore {
    override fun getString(key: String): String? = prefs.getString(key, null)

    override fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    companion object {
        const val PREFS_NAME = "launcher_prefs"

        fun create(context: Context, name: String = PREFS_NAME): SharedPreferencesStore =
            SharedPreferencesStore(context.getSharedPreferences(name, Context.MODE_PRIVATE))
    }
}
