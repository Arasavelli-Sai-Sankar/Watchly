package com.watchly.tv.data.sample

import com.watchly.tv.data.model.Profile

object SampleProfiles {
    val avatarColors = listOf(0xFF8B5CF6, 0xFF06B6D4, 0xFFF43F5E, 0xFFF59E0B, 0xFF10B981)
    val profiles = listOf(
        Profile(1, "Main", avatarColors[0]),
        Profile(2, "Guest", avatarColors[1])
    )
}
