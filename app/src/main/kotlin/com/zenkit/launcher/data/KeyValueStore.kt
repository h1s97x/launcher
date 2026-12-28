package com.zenkit.launcher.data

interface KeyValueStore {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
}
