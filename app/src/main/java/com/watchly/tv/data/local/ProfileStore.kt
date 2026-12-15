package com.watchly.tv.data.local

import android.content.Context
import com.watchly.tv.data.model.Profile
import com.watchly.tv.data.sample.SampleProfiles
import org.json.JSONArray
import org.json.JSONObject

class ProfileStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("watchly_profiles", Context.MODE_PRIVATE)

    fun all(): List<Profile> {
        val saved = prefs.getString("profiles", null)
            ?: return SampleProfiles.profiles

        return runCatching {
            val json = JSONArray(saved)

            (0 until json.length()).mapNotNull { index ->
                val item = json.optJSONObject(index)
                    ?: return@mapNotNull null

                val id = item.optInt("id", -1)
                val name = item.optString("name", "").trim()

                if (id < 0 || name.isBlank()) {
                    null
                } else {
                    Profile(
                        id = id,
                        name = name,
                        avatarColor = item.optLong(
                            "avatarColor",
                            SampleProfiles.avatarColors[0]
                        ),
                        backendId = item.optString("backendId")
                            .takeIf { it.isNotBlank() && it != "null" }
                    )
                }
            }.ifEmpty {
                SampleProfiles.profiles
            }
        }.getOrDefault(SampleProfiles.profiles)
    }

    fun save(profiles: List<Profile>) {
        val json = JSONArray()

        profiles.forEach { profile ->
            json.put(
                JSONObject().apply {
                    put("id", profile.id)
                    put("name", profile.name)
                    put("avatarColor", profile.avatarColor)
                    put("backendId", profile.backendId)
                }
            )
        }

        prefs.edit()
            .putString("profiles", json.toString())
            .apply()
    }
}
