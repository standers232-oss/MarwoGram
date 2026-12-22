/*
 * MarwoGram — unified Android fork combining AyuGram, exteraGram & MawGram
 * Author: vederl
 * Licensed under GNU GPL v3 or later.
 */

package com.marwogram.messenger

import android.app.Activity
import android.content.SharedPreferences
import com.exteragram.messenger.ExteraConfig
import com.radolyn.ayugram.AyuConfig
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.NotificationCenter
import org.telegram.messenger.SharedConfig

object MarwoConfig {

    enum class StylePreset(val id: Int, val title: String) {
        TELEGRAM(0, "Telegram"),
        BASE_MD3(1, "baseMD3"),
        MD3E(2, "MD3E (Expressive)"),
        GLASS_MD3E(3, "Glass + MD3E");

        companion object {
            fun fromId(id: Int): StylePreset = entries.firstOrNull { it.id == id } ?: GLASS_MD3E
        }
    }

    enum class TypingAnimStyle(val id: Int, val title: String) {
        DEFAULT(0, "По умолчанию"),
        GLOW(1, "Свечение"),
        WAVE(2, "Волна"),
        SPARKLE(3, "Искры");

        companion object {
            fun fromId(id: Int): TypingAnimStyle = entries.firstOrNull { it.id == id } ?: DEFAULT
        }
    }

    enum class PerformanceProfile(val id: Int, val title: String) {
        ULTRA(0, "Ultra"),
        BALANCED(1, "Balanced"),
        BATTERY_SAVER(2, "Battery Saver"),
        TURBO(3, "Turbo");

        companion object {
            fun fromId(id: Int): PerformanceProfile = entries.firstOrNull { it.id == id } ?: BALANCED
        }
    }

    private const val PREFS_NAME = "marwoconfig"

    private val prefs: SharedPreferences by lazy {
        ApplicationLoader.applicationContext.getSharedPreferences(PREFS_NAME, Activity.MODE_PRIVATE)
    }

    // MawGram Style & Visuals
    var stylePresetId: Int
        get() = prefs.getInt("style_preset", StylePreset.GLASS_MD3E.id)
        set(value) = prefs.edit().putInt("style_preset", value).apply()

    var glassBlurEnabled: Boolean
        get() = prefs.getBoolean("glass_blur", true)
        set(value) = prefs.edit().putBoolean("glass_blur", value).apply()

    var glassPanelOpacity: Int
        get() = prefs.getInt("glass_panel_opacity", 78)
        set(value) = prefs.edit().putInt("glass_panel_opacity", value.coerceIn(20, 100)).apply()

    var catsOnComposer: Boolean
        get() = prefs.getBoolean("cats_on_composer", true)
        set(value) = prefs.edit().putBoolean("cats_on_composer", value).apply()

    var typingAnimStyleId: Int
        get() = prefs.getInt("typing_anim_style", TypingAnimStyle.GLOW.id)
        set(value) = prefs.edit().putInt("typing_anim_style", value).apply()

    var bassSoundsEnabled: Boolean
        get() = prefs.getBoolean("bass_sounds", false)
        set(value) = prefs.edit().putBoolean("bass_sounds", value).apply()

    var musicIslandEnabled: Boolean
        get() = prefs.getBoolean("music_island", true)
        set(value) = prefs.edit().putBoolean("music_island", value).apply()

    var sideRailEnabled: Boolean
        get() = prefs.getBoolean("side_rail", false)
        set(value) = prefs.edit().putBoolean("side_rail", value).apply()

    var quickChatsBarEnabled: Boolean
        get() = prefs.getBoolean("quick_chats_bar", false)
        set(value) = prefs.edit().putBoolean("quick_chats_bar", value).apply()

    // LiteGram toggles (hide clutter)
    var liteHideWallet: Boolean
        get() = prefs.getBoolean("lite_hide_wallet", false)
        set(value) = prefs.edit().putBoolean("lite_hide_wallet", value).apply()

    var liteHideStars: Boolean
        get() = prefs.getBoolean("lite_hide_stars", false)
        set(value) = prefs.edit().putBoolean("lite_hide_stars", value).apply()

    var liteHideGifts: Boolean
        get() = prefs.getBoolean("lite_hide_gifts", false)
        set(value) = prefs.edit().putBoolean("lite_hide_gifts", value).apply()

    var liteHideCalls: Boolean
        get() = prefs.getBoolean("lite_hide_calls", false)
        set(value) = prefs.edit().putBoolean("lite_hide_calls", value).apply()

    // MawGram Privacy, Safety & Chat UX
    var streamerModeEnabled: Boolean
        get() = prefs.getBoolean("streamer_mode", false)
        set(value) = prefs.edit().putBoolean("streamer_mode", value).apply()

    var floodCollapseEnabled: Boolean
        get() = prefs.getBoolean("flood_collapse", false)
        set(value) = prefs.edit().putBoolean("flood_collapse", value).apply()

    var keywordRadarEnabled: Boolean
        get() = prefs.getBoolean("keyword_radar", false)
        set(value) = prefs.edit().putBoolean("keyword_radar", value).apply()

    var saveTtlMedia: Boolean
        get() = prefs.getBoolean("save_ttl_media", true)
        set(value) = prefs.edit().putBoolean("save_ttl_media", value).apply()

    var safetySecretGuard: Boolean
        get() = prefs.getBoolean("safety_secret_guard", true)
        set(value) = prefs.edit().putBoolean("safety_secret_guard", value).apply()

    var performanceProfileId: Int
        get() = prefs.getInt("performance_profile", PerformanceProfile.BALANCED.id)
        set(value) = prefs.edit().putInt("performance_profile", value).apply()

    fun applyStylePreset(preset: StylePreset) {
        stylePresetId = preset.id
        when (preset) {
            StylePreset.TELEGRAM -> {
                ExteraConfig.dividerStyle = ExteraConfig.DividerStyle.LINE
                ExteraConfig.sectionRadius = 12f
                ExteraConfig.newSwitchStyle = false
                ExteraConfig.newSliderStyle = false
                ExteraConfig.newLoadingStyle = false
                ExteraConfig.newChatHeaderStyle = false
                ExteraConfig.newNavigationBarStyle = false
                ExteraConfig.newFabStyle = false
                ExteraConfig.newProfileActionsStyle = false
                ExteraConfig.newPlayerStyle = false
                ExteraConfig.glassMessageMenu = false
                ExteraConfig.transitionAnimation = ExteraConfig.TransitionAnimation.DEFAULT
                glassBlurEnabled = false
            }
            StylePreset.BASE_MD3 -> {
                ExteraConfig.dividerStyle = ExteraConfig.DividerStyle.SEGMENTS
                ExteraConfig.sectionRadius = 20f
                ExteraConfig.newSwitchStyle = true
                ExteraConfig.newSliderStyle = true
                ExteraConfig.newLoadingStyle = true
                ExteraConfig.newChatHeaderStyle = true
                ExteraConfig.newNavigationBarStyle = true
                ExteraConfig.newFabStyle = true
                ExteraConfig.newProfileActionsStyle = true
                ExteraConfig.newPlayerStyle = false
                ExteraConfig.glassMessageMenu = false
                ExteraConfig.transitionAnimation = ExteraConfig.TransitionAnimation.AOSP
                glassBlurEnabled = false
            }
            StylePreset.MD3E -> {
                ExteraConfig.dividerStyle = ExteraConfig.DividerStyle.SEGMENTS
                ExteraConfig.sectionRadius = 24f
                ExteraConfig.avatarCorners = 28f
                ExteraConfig.newSwitchStyle = true
                ExteraConfig.newSliderStyle = true
                ExteraConfig.newLoadingStyle = true
                ExteraConfig.newChatHeaderStyle = true
                ExteraConfig.newNavigationBarStyle = true
                ExteraConfig.newFabStyle = true
                ExteraConfig.newProfileActionsStyle = true
                ExteraConfig.newPlayerStyle = true
                ExteraConfig.gooeyAvatarAnimation = true
                ExteraConfig.glassMessageMenu = false
                ExteraConfig.transitionAnimation = ExteraConfig.TransitionAnimation.SPRING
                glassBlurEnabled = false
            }
            StylePreset.GLASS_MD3E -> {
                ExteraConfig.dividerStyle = ExteraConfig.DividerStyle.SEGMENTS
                ExteraConfig.sectionRadius = 26f
                ExteraConfig.avatarCorners = 28f
                ExteraConfig.newSwitchStyle = true
                ExteraConfig.newSliderStyle = true
                ExteraConfig.newLoadingStyle = true
                ExteraConfig.newChatHeaderStyle = true
                ExteraConfig.newNavigationBarStyle = true
                ExteraConfig.newFabStyle = true
                ExteraConfig.newProfileActionsStyle = true
                ExteraConfig.newPlayerStyle = true
                ExteraConfig.gooeyAvatarAnimation = true
                ExteraConfig.glassMessageMenu = true
                ExteraConfig.glassOutlineStyle = ExteraConfig.GlassOutlineStyle.GLARE
                ExteraConfig.headerBlurStyle = ExteraConfig.HeaderBlurStyle.PROGRESSIVE
                ExteraConfig.playerCoverColors = true
                ExteraConfig.playerRhythmBackground = true
                ExteraConfig.transitionAnimation = ExteraConfig.TransitionAnimation.SPRING
                glassBlurEnabled = true
            }
        }
        NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.mainUserInfoChanged)
    }

    fun applyPerformanceProfile(profile: PerformanceProfile) {
        performanceProfileId = profile.id
        when (profile) {
            PerformanceProfile.ULTRA -> {
                glassBlurEnabled = true
                ExteraConfig.glassMessageMenu = true
                ExteraConfig.playerParticles = true
                ExteraConfig.gooeyAvatarAnimation = true
                SharedConfig.setAnimationsEnabled(true)
            }
            PerformanceProfile.BALANCED -> {
                glassBlurEnabled = true
                ExteraConfig.playerParticles = false
                ExteraConfig.gooeyAvatarAnimation = true
                SharedConfig.setAnimationsEnabled(true)
            }
            PerformanceProfile.BATTERY_SAVER -> {
                glassBlurEnabled = false
                ExteraConfig.glassMessageMenu = false
                ExteraConfig.playerParticles = false
                ExteraConfig.gooeyAvatarAnimation = false
                ExteraConfig.forceSnow = false
            }
            PerformanceProfile.TURBO -> {
                glassBlurEnabled = false
                ExteraConfig.glassMessageMenu = false
                ExteraConfig.playerParticles = false
                ExteraConfig.gooeyAvatarAnimation = false
                ExteraConfig.transitionAnimation = ExteraConfig.TransitionAnimation.DEFAULT
            }
        }
    }

    fun setAyuBoolean(key: String, value: Boolean) {
        AyuConfig.editor.putBoolean(key, value).apply()
        when (key) {
            "sendReadPackets" -> AyuConfig.sendReadPackets = value
            "sendOnlinePackets" -> AyuConfig.sendOnlinePackets = value
            "sendUploadProgress" -> AyuConfig.sendUploadProgress = value
            "sendOfflinePacketAfterOnline" -> AyuConfig.sendOfflinePacketAfterOnline = value
            "markReadAfterSend" -> AyuConfig.markReadAfterSend = value
            "useScheduledMessages" -> AyuConfig.useScheduledMessages = value
            "saveDeletedMessages" -> AyuConfig.saveDeletedMessages = value
            "saveMessagesHistory" -> AyuConfig.saveMessagesHistory = value
            "saveMedia" -> AyuConfig.saveMedia = value
            "saveFormatting" -> AyuConfig.saveFormatting = value
            "saveReactions" -> AyuConfig.saveReactions = value
            "keepAliveService" -> AyuConfig.keepAliveService = value
            "disableAds" -> AyuConfig.disableAds = value
            "localPremium" -> AyuConfig.localPremium = value
            "regexFiltersEnabled" -> AyuConfig.regexFiltersEnabled = value
            "showGhostToggleInDrawer" -> AyuConfig.showGhostToggleInDrawer = value
            "showKillButtonInDrawer" -> AyuConfig.showKillButtonInDrawer = value
        }
    }
}
