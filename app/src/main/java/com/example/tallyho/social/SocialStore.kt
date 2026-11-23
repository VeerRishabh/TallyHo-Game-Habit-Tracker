package com.example.tallyho.social

import android.content.Context

/** Remembers on this device that you joined (uid, display name, friend code). */
class SocialStore(context: Context) {
    private val prefs = context.getSharedPreferences("social", Context.MODE_PRIVATE)

    val joined: Boolean get() = prefs.getString("uid", null) != null
    val friendCode: String? get() = prefs.getString("code", null)

    fun profile(): Profile? {
        val uid = prefs.getString("uid", null) ?: return null
        return Profile(uid, prefs.getString("name", "") ?: "", prefs.getString("code", "") ?: "")
    }

    fun save(profile: Profile) {
        prefs.edit().putString("uid", profile.uid).putString("name", profile.displayName)
            .putString("code", profile.friendCode).apply()
    }

    fun clear() = prefs.edit().clear().apply()
}
