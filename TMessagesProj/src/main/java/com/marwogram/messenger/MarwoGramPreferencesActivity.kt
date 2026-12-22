/*
 * MarwoGram — unified Settings tab combining MawGram styles/features,
 * AyuGram Ghost/Spy features, and exteraGram Plugins Engine.
 * Author: vederl
 * Licensed under GNU GPL v3 or later.
 */

package com.marwogram.messenger

import android.content.Context
import android.view.View
import com.exteragram.messenger.glassMessageMenu
import com.exteragram.messenger.hidePhoneNumber
import com.exteragram.messenger.immersiveDrawerAnimation
import com.exteragram.messenger.lyricsOnline
import com.exteragram.messenger.navigationDrawer
import com.exteragram.messenger.newNavigationBarStyle
import com.exteragram.messenger.newPlayerStyle
import com.exteragram.messenger.playerCoverColors
import com.exteragram.messenger.playerRhythmBackground
import com.exteragram.messenger.plugins.PluginsController
import com.exteragram.messenger.plugins.ui.PluginsActivity
import com.exteragram.messenger.preferences.BasePreferencesActivity
import com.exteragram.messenger.preferences.GeneralPreferencesActivity
import com.exteragram.messenger.preferences.OtherPreferencesActivity
import com.exteragram.messenger.preferences.appearance.AppearancePreferencesActivity
import com.exteragram.messenger.preferences.chats.ChatsPreferencesActivity
import com.exteragram.messenger.preferences.components.HeaderSettingsCell
import com.radolyn.ayugram.AyuConfig
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class MarwoGramPreferencesActivity : BasePreferencesActivity() {

    enum class ItemId {
        HEADER,
        CHECK_UPDATES,

        // Styles (MawGram & MD3E)
        STYLE_PRESET,
        GLASS_BLUR,
        TYPING_ANIM,
        APPEARANCE_MORE,

        // MawGram Features
        CATS_ON_COMPOSER,
        BASS_SOUNDS,
        MUSIC_ISLAND,
        SIDE_RAIL,
        QUICK_CHATS_BAR,
        STREAMER_MODE,
        FLOOD_COLLAPSE,
        KEYWORD_RADAR,
        SAVE_TTL_MEDIA,
        SAFETY_GUARD,
        PERFORMANCE_PROFILE,
        LITE_TOGGLES_EXPAND,
        LITE_HIDE_WALLET,
        LITE_HIDE_STARS,
        LITE_HIDE_GIFTS,
        LITE_HIDE_CALLS,

        // AyuGram Features
        GHOST_MODE_EXPAND,
        AYU_SEND_READ,
        AYU_SEND_ONLINE,
        AYU_SEND_TYPING,
        AYU_MARK_READ_AFTER_SEND,
        AYU_SCHEDULED_MESSAGES,
        AYU_SAVE_DELETED,
        AYU_SAVE_EDITS,
        AYU_SAVE_MEDIA,
        AYU_DISABLE_ADS,
        AYU_LOCAL_PREMIUM,
        AYU_DRAWER_GHOST,
        AYU_DRAWER_KILL,
        AYU_MESSAGE_SAVING,
        AYU_REGEX_FILTERS,

        // exteraGram Plugins & Sections
        PLUGINS_ENGINE,
        EXTERA_GENERAL,
        EXTERA_CHATS,
        EXTERA_OTHER;

        val id: Int get() = ordinal + 100
    }

    private lateinit var headerCell: HeaderSettingsCell
    private var ghostExpanded = false
    private var liteExpanded = false

    override fun getTitle(): String = "MarwoGram"
    override fun needHideTitle(): Boolean = true

    override fun createView(context: Context): View {
        headerCell = HeaderSettingsCell(context)
        return super.createView(context)
    }

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(UItem.asCustomShadow(headerCell, 198).setId(ItemId.HEADER.id))
        items.add(UItem.asButton(ItemId.CHECK_UPDATES.id, R.drawable.msg_download, "Проверить обновления", "GitHub Releases"))
        items.add(UItem.asShadow())

        // 1. Стили (MawGram + MD3E)
        items.add(UItem.asHeader("Стили (MawGram & MD3E)"))
        val currentStyle = MarwoConfig.StylePreset.fromId(MarwoConfig.stylePresetId)
        items.add(
            UItem.asButton(ItemId.STYLE_PRESET.id, R.drawable.msg_theme, "Стиль интерфейса", currentStyle.title)
        )
        items.add(
            UItem.asCheck(ItemId.GLASS_BLUR.id, "Эффект стекла и размытия (Glass Blur)")
                .setChecked(MarwoConfig.glassBlurEnabled)
        )
        val currentTyping = MarwoConfig.TypingAnimStyle.fromId(MarwoConfig.typingAnimStyleId)
        items.add(
            UItem.asButton(ItemId.TYPING_ANIM.id, R.drawable.msg_edit, "Анимация печати", currentTyping.title)
        )
        items.add(
            UItem.asButton(ItemId.APPEARANCE_MORE.id, R.drawable.msg_palette, "Тонкая настройка вида (exteraGram)")
        )
        items.add(UItem.asShadow())

        // 2. Плагины (exteraGram Engine)
        items.add(UItem.asHeader("Плагины (exteraGram)"))
        val pluginsSubtitle = if (PluginsController.isPluginEngineSupported()) "Python SDK активен" else "Только в Full-сборке"
        items.add(
            UItem.asButton(ItemId.PLUGINS_ENGINE.id, R.drawable.msg_plugins, "Плагины и каталог", pluginsSubtitle)
        )
        items.add(UItem.asShadow())

        // 3. Функции AyuGram (Призрак и История)
        items.add(UItem.asHeader("AyuGram: Призрак и сохранение"))
        val ghostActive = AyuConfig.isGhostModeActive()
        items.add(
            UItem.asButton(
                ItemId.GHOST_MODE_EXPAND.id,
                R.drawable.msg_secret,
                "Режим призрака (Ghost Mode)",
                if (ghostActive) "Вкл (нажми для деталей)" else "Выкл (нажми для деталей)"
            )
        )
        if (ghostExpanded) {
            items.add(UItem.asCheck(ItemId.AYU_SEND_READ.id, "Не отправлять статус прочтения").setChecked(!AyuConfig.sendReadPackets))
            items.add(UItem.asCheck(ItemId.AYU_SEND_ONLINE.id, "Не отправлять статус «В сети»").setChecked(!AyuConfig.sendOnlinePackets))
            items.add(UItem.asCheck(ItemId.AYU_SEND_TYPING.id, "Скрыть набор текста и запись").setChecked(!AyuConfig.sendUploadProgress))
            items.add(UItem.asCheck(ItemId.AYU_MARK_READ_AFTER_SEND.id, "Читать после отправки сообщения").setChecked(AyuConfig.markReadAfterSend))
            items.add(UItem.asCheck(ItemId.AYU_SCHEDULED_MESSAGES.id, "Отправлять как отложенные").setChecked(AyuConfig.useScheduledMessages))
        }
        items.add(UItem.asCheck(ItemId.AYU_SAVE_DELETED.id, "Сохранять удалённые сообщения").setChecked(AyuConfig.saveDeletedMessages))
        items.add(UItem.asCheck(ItemId.AYU_SAVE_EDITS.id, "Сохранять историю редактирования").setChecked(AyuConfig.saveMessagesHistory))
        items.add(UItem.asCheck(ItemId.AYU_SAVE_MEDIA.id, "Сохранять медиафайлы").setChecked(AyuConfig.saveMedia))
        items.add(UItem.asCheck(ItemId.AYU_DISABLE_ADS.id, "Убрать рекламу в каналах").setChecked(AyuConfig.disableAds))
        items.add(UItem.asCheck(ItemId.AYU_LOCAL_PREMIUM.id, "Локальный Telegram Premium").setChecked(AyuConfig.localPremium))
        items.add(UItem.asCheck(ItemId.AYU_DRAWER_GHOST.id, "Тумблер призрака в боковом меню").setChecked(AyuConfig.showGhostToggleInDrawer))
        items.add(UItem.asCheck(ItemId.AYU_DRAWER_KILL.id, "Кнопка «Закрыть» в боковом меню").setChecked(AyuConfig.showKillButtonInDrawer))
        items.add(UItem.asButton(ItemId.AYU_MESSAGE_SAVING.id, R.drawable.msg_archive, "Правила сохранения сообщений"))
        items.add(UItem.asButton(ItemId.AYU_REGEX_FILTERS.id, R.drawable.msg_search, "Фильтры сообщений (RegEx)"))
        items.add(UItem.asShadow())

        // 4. Фишки MawGram (Визуал, UX, Приватность)
        items.add(UItem.asHeader("MawGram: Фишки и приватность"))
        items.add(UItem.asCheck(ItemId.CATS_ON_COMPOSER.id, "Котики на панели ввода (Komaru)").setChecked(MarwoConfig.catsOnComposer))
        items.add(UItem.asCheck(ItemId.BASS_SOUNDS.id, "Звуки интерфейса (Bass Sounds)").setChecked(MarwoConfig.bassSoundsEnabled))
        items.add(UItem.asCheck(ItemId.MUSIC_ISLAND.id, "Музыкальный остров и тексты (Now Playing)").setChecked(MarwoConfig.musicIslandEnabled))
        items.add(UItem.asCheck(ItemId.SIDE_RAIL.id, "Боковая панель навигации (Side Rail)").setChecked(MarwoConfig.sideRailEnabled))
        items.add(UItem.asCheck(ItemId.QUICK_CHATS_BAR.id, "Панель быстрых чатов").setChecked(MarwoConfig.quickChatsBarEnabled))
        items.add(UItem.asCheck(ItemId.STREAMER_MODE.id, "Режим стримера (скрытие данных)").setChecked(MarwoConfig.streamerModeEnabled))
        items.add(UItem.asCheck(ItemId.FLOOD_COLLAPSE.id, "Сворачивать однотипный флуд").setChecked(MarwoConfig.floodCollapseEnabled))
        items.add(UItem.asCheck(ItemId.KEYWORD_RADAR.id, "Радар ключевых слов").setChecked(MarwoConfig.keywordRadarEnabled))
        items.add(UItem.asCheck(ItemId.SAVE_TTL_MEDIA.id, "Автосохранение одноразовых медиа").setChecked(MarwoConfig.saveTtlMedia))
        items.add(UItem.asCheck(ItemId.SAFETY_GUARD.id, "Защита от утечки секретов и фишинга").setChecked(MarwoConfig.safetySecretGuard))

        val currentPerf = MarwoConfig.PerformanceProfile.fromId(MarwoConfig.performanceProfileId)
        items.add(
            UItem.asButton(ItemId.PERFORMANCE_PROFILE.id, R.drawable.msg_speed, "Профиль производительности", currentPerf.title)
        )
        items.add(
            UItem.asButton(
                ItemId.LITE_TOGGLES_EXPAND.id,
                R.drawable.msg_settings,
                "LiteGram (скрытие лишних разделов)",
                if (liteExpanded) "Свернуть" else "Развернуть"
            )
        )
        if (liteExpanded) {
            items.add(UItem.asCheck(ItemId.LITE_HIDE_WALLET.id, "Скрыть Wallet").setChecked(MarwoConfig.liteHideWallet))
            items.add(UItem.asCheck(ItemId.LITE_HIDE_STARS.id, "Скрыть Stars").setChecked(MarwoConfig.liteHideStars))
            items.add(UItem.asCheck(ItemId.LITE_HIDE_GIFTS.id, "Скрыть Подарки").setChecked(MarwoConfig.liteHideGifts))
            items.add(UItem.asCheck(ItemId.LITE_HIDE_CALLS.id, "Скрыть Звонки").setChecked(MarwoConfig.liteHideCalls))
        }
        items.add(UItem.asShadow())

        // 5. Основные разделы exteraGram
        items.add(UItem.asHeader("Дополнительные настройки"))
        items.add(UItem.asButton(ItemId.EXTERA_GENERAL.id, R.drawable.msg_media, getString(R.string.General)))
        items.add(UItem.asButton(ItemId.EXTERA_CHATS.id, R.drawable.msg_discussion, getString(R.string.SearchAllChatsShort)))
        items.add(UItem.asButton(ItemId.EXTERA_OTHER.id, R.drawable.msg_fave, getString(R.string.LocalOther)))
        items.add(UItem.asShadow())
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        when (item.id) {
            ItemId.CHECK_UPDATES.id -> {
                MarwoUpdater.checkForUpdates(parentActivity, true)
            }
            ItemId.STYLE_PRESET.id -> {
                val options = MarwoConfig.StylePreset.entries.map { it.title }.toTypedArray()
                showListDialog(item, options, "Выберите стиль интерфейса", MarwoConfig.stylePresetId) { index ->
                    val preset = MarwoConfig.StylePreset.fromId(index)
                    MarwoConfig.applyStylePreset(preset)
                    parentLayout?.rebuildAllFragmentViews(true, true)
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Стиль «${preset.title}» применён").show()
                }
            }
            ItemId.GLASS_BLUR.id -> toggleBooleanSettingAndRefresh(item) {
                MarwoConfig.glassBlurEnabled = it
                glassMessageMenu = it
                parentLayout?.rebuildAllFragmentViews(true, true)
            }
            ItemId.TYPING_ANIM.id -> {
                val options = MarwoConfig.TypingAnimStyle.entries.map { it.title }.toTypedArray()
                showListDialog(item, options, "Анимация печати", MarwoConfig.typingAnimStyleId) { index ->
                    MarwoConfig.typingAnimStyleId = index
                }
            }
            ItemId.APPEARANCE_MORE.id -> presentFragment(AppearancePreferencesActivity())

            ItemId.PLUGINS_ENGINE.id -> {
                if (PluginsController.isPluginEngineSupported()) {
                    presentFragment(PluginsActivity())
                } else {
                    BulletinFactory.of(this).createErrorBulletin("Движок плагинов доступен только в Full-сборке").show()
                }
            }

            ItemId.GHOST_MODE_EXPAND.id -> {
                ghostExpanded = !ghostExpanded
                listView.adapter?.update(true)
            }
            ItemId.AYU_SEND_READ.id -> toggleBooleanSettingAndRefresh(item) { MarwoConfig.setAyuBoolean("sendReadPackets", !it) }
            ItemId.AYU_SEND_ONLINE.id -> toggleBooleanSettingAndRefresh(item) { MarwoConfig.setAyuBoolean("sendOnlinePackets", !it) }
            ItemId.AYU_SEND_TYPING.id -> toggleBooleanSettingAndRefresh(item) { MarwoConfig.setAyuBoolean("sendUploadProgress", !it) }
            ItemId.AYU_MARK_READ_AFTER_SEND.id -> toggleBooleanSettingAndRefresh(item) { MarwoConfig.setAyuBoolean("markReadAfterSend", it) }
            ItemId.AYU_SCHEDULED_MESSAGES.id -> toggleBooleanSettingAndRefresh(item) { MarwoConfig.setAyuBoolean("useScheduledMessages", it) }
            ItemId.AYU_SAVE_DELETED.id -> toggleBooleanSettingAndRefresh(item) { MarwoConfig.setAyuBoolean("saveDeletedMessages", it) }
            ItemId.AYU_SAVE_EDITS.id -> toggleBooleanSettingAndRefresh(item) { MarwoConfig.setAyuBoolean("saveMessagesHistory", it) }
            ItemId.AYU_SAVE_MEDIA.id -> toggleBooleanSettingAndRefresh(item) { MarwoConfig.setAyuBoolean("saveMedia", it) }
            ItemId.AYU_DISABLE_ADS.id -> toggleBooleanSettingAndRefresh(item) { MarwoConfig.setAyuBoolean("disableAds", it) }
            ItemId.AYU_LOCAL_PREMIUM.id -> toggleBooleanSettingAndRefresh(item) { MarwoConfig.setAyuBoolean("localPremium", it) }
            ItemId.AYU_DRAWER_GHOST.id -> toggleBooleanSettingAndRefresh(item) { MarwoConfig.setAyuBoolean("showGhostToggleInDrawer", it) }
            ItemId.AYU_DRAWER_KILL.id -> toggleBooleanSettingAndRefresh(item) { MarwoConfig.setAyuBoolean("showKillButtonInDrawer", it) }
            ItemId.AYU_MESSAGE_SAVING.id -> {
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Правила сохранения: используйте переключатели выше").show()
            }
            ItemId.AYU_REGEX_FILTERS.id -> {
                toggleBooleanSettingAndRefresh(item) { MarwoConfig.setAyuBoolean("regexFiltersEnabled", !AyuConfig.regexFiltersEnabled) }
            }

            ItemId.CATS_ON_COMPOSER.id -> toggleBooleanSettingAndRefresh(item) { MarwoConfig.catsOnComposer = it }
            ItemId.BASS_SOUNDS.id -> toggleBooleanSettingAndRefresh(item) { MarwoConfig.bassSoundsEnabled = it }
            ItemId.MUSIC_ISLAND.id -> toggleBooleanSettingAndRefresh(item) {
                MarwoConfig.musicIslandEnabled = it
                lyricsOnline = it
                newPlayerStyle = it
                playerCoverColors = it
                playerRhythmBackground = it
            }
            ItemId.SIDE_RAIL.id -> toggleBooleanSettingAndRefresh(item) {
                MarwoConfig.sideRailEnabled = it
                navigationDrawer = it
                newNavigationBarStyle = it
                immersiveDrawerAnimation = it
                parentLayout?.rebuildAllFragmentViews(true, true)
            }
            ItemId.QUICK_CHATS_BAR.id -> toggleBooleanSettingAndRefresh(item) { MarwoConfig.quickChatsBarEnabled = it }
            ItemId.STREAMER_MODE.id -> toggleBooleanSettingAndRefresh(item) {
                MarwoConfig.streamerModeEnabled = it
                hidePhoneNumber = it
                parentLayout?.rebuildAllFragmentViews(true, true)
            }
            ItemId.FLOOD_COLLAPSE.id -> toggleBooleanSettingAndRefresh(item) { MarwoConfig.floodCollapseEnabled = it }
            ItemId.KEYWORD_RADAR.id -> toggleBooleanSettingAndRefresh(item) { MarwoConfig.keywordRadarEnabled = it }
            ItemId.SAVE_TTL_MEDIA.id -> toggleBooleanSettingAndRefresh(item) { MarwoConfig.saveTtlMedia = it }
            ItemId.SAFETY_GUARD.id -> toggleBooleanSettingAndRefresh(item) { MarwoConfig.safetySecretGuard = it }
            ItemId.PERFORMANCE_PROFILE.id -> {
                val options = MarwoConfig.PerformanceProfile.entries.map { it.title }.toTypedArray()
                showListDialog(item, options, "Профиль производительности", MarwoConfig.performanceProfileId) { index ->
                    val profile = MarwoConfig.PerformanceProfile.fromId(index)
                    MarwoConfig.applyPerformanceProfile(profile)
                    parentLayout?.rebuildAllFragmentViews(true, true)
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Профиль «${profile.title}» применён").show()
                }
            }
            ItemId.LITE_TOGGLES_EXPAND.id -> {
                liteExpanded = !liteExpanded
                listView.adapter?.update(true)
            }
            ItemId.LITE_HIDE_WALLET.id -> toggleBooleanSettingAndRefresh(item) {
                MarwoConfig.liteHideWallet = it
                parentLayout?.rebuildAllFragmentViews(true, true)
            }
            ItemId.LITE_HIDE_STARS.id -> toggleBooleanSettingAndRefresh(item) {
                MarwoConfig.liteHideStars = it
                parentLayout?.rebuildAllFragmentViews(true, true)
            }
            ItemId.LITE_HIDE_GIFTS.id -> toggleBooleanSettingAndRefresh(item) {
                MarwoConfig.liteHideGifts = it
                parentLayout?.rebuildAllFragmentViews(true, true)
            }
            ItemId.LITE_HIDE_CALLS.id -> toggleBooleanSettingAndRefresh(item) {
                MarwoConfig.liteHideCalls = it
                parentLayout?.rebuildAllFragmentViews(true, true)
            }

            ItemId.EXTERA_GENERAL.id -> presentFragment(GeneralPreferencesActivity())
            ItemId.EXTERA_CHATS.id -> presentFragment(ChatsPreferencesActivity())
            ItemId.EXTERA_OTHER.id -> presentFragment(OtherPreferencesActivity())
        }
    }
}
