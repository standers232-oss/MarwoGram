/*
 * MarwoGram — theme-aware GitHub Releases auto-updater & downloader
 * Author: vederl
 * Licensed under GNU GPL v3 or later.
 */

package com.marwogram.messenger

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Environment
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.graphics.ColorUtils
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.AndroidUtilities.dp
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.BuildConfig
import org.telegram.messenger.FileLog
import org.telegram.messenger.R
import org.telegram.messenger.Utilities
import org.telegram.ui.ActionBar.BottomSheet
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.LayoutHelper
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

object MarwoUpdater {

    private const val REPO_LATEST_URL = "https://api.github.com/repos/standers232-oss/MarwoGram/releases/latest"
    private const val PREF_LAST_CHECK = "marwo_last_update_check"
    private const val CHECK_INTERVAL_MS = 6L * 60L * 60L * 1000L

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    data class ReleaseInfo(
        val tag: String,
        val buildNumber: Int,
        val name: String,
        val notes: String,
        val apkUrl: String,
        val apkName: String,
        val sizeBytes: Long
    )

    private fun currentBuildNumber(): Int {
        val ver = BuildConfig.VERSION_NAME ?: ""
        val match = Regex("""-v(\d+)""").find(ver)
        return match?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 9
    }

    @JvmStatic
    fun checkForUpdates(activity: Activity?, force: Boolean) {
        if (activity == null || activity.isFinishing) return
        val prefs = ApplicationLoader.applicationContext.getSharedPreferences("marwoconfig", Activity.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        if (!force && now - prefs.getLong(PREF_LAST_CHECK, 0L) < CHECK_INTERVAL_MS) {
            return
        }
        prefs.edit().putLong(PREF_LAST_CHECK, now).apply()

        Utilities.globalQueue.postRunnable {
            try {
                val req = Request.Builder()
                    .url(REPO_LATEST_URL)
                    .header("Accept", "application/vnd.github+json")
                    .header("User-Agent", "MarwoGram-Updater")
                    .build()

                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        if (force) {
                            AndroidUtilities.runOnUIThread {
                                BulletinFactory.global().createErrorBulletin("Не удалось проверить обновления (${resp.code})").show()
                            }
                        }
                        return@postRunnable
                    }
                    val json = JSONObject(resp.body?.string() ?: return@postRunnable)
                    val tag = json.optString("tag_name", "")
                    val releaseNum = tag.removePrefix("v").toIntOrNull() ?: 0
                    val assets = json.optJSONArray("assets")
                    var apkUrl = ""
                    var apkName = "MarwoGram.apk"
                    var sizeBytes = 0L
                    if (assets != null) {
                        for (i in 0 until assets.length()) {
                            val asset = assets.getJSONObject(i)
                            val name = asset.optString("name", "")
                            if (name.endsWith(".apk", ignoreCase = true)) {
                                apkUrl = asset.optString("browser_download_url", "")
                                apkName = name
                                sizeBytes = asset.optLong("size", 0L)
                                break
                            }
                        }
                    }

                    if (apkUrl.isEmpty() || releaseNum <= currentBuildNumber()) {
                        if (force) {
                            AndroidUtilities.runOnUIThread {
                                BulletinFactory.global().createSimpleBulletin(R.raw.info, "У вас актуальная версия MarwoGram").show()
                            }
                        }
                        return@postRunnable
                    }

                    val info = ReleaseInfo(
                        tag = tag,
                        buildNumber = releaseNum,
                        name = json.optString("name", "MarwoGram $tag"),
                        notes = json.optString("body", "").ifBlank { "Новое обновление MarwoGram готово к установке." },
                        apkUrl = apkUrl,
                        apkName = apkName,
                        sizeBytes = sizeBytes
                    )
                    AndroidUtilities.runOnUIThread {
                        if (!activity.isFinishing) {
                            showUpdateSheet(activity, info)
                        }
                    }
                }
            } catch (e: Exception) {
                FileLog.e(e)
                if (force) {
                    AndroidUtilities.runOnUIThread {
                        BulletinFactory.global().createErrorBulletin("Ошибка проверки обновлений").show()
                    }
                }
            }
        }
    }

    fun showUpdateSheet(activity: Activity, info: ReleaseInfo) {
        val style = MarwoConfig.StylePreset.fromId(MarwoConfig.stylePresetId)
        val isGlass = style == MarwoConfig.StylePreset.GLASS_MD3E || MarwoConfig.glassBlurEnabled
        val isExpressive = style == MarwoConfig.StylePreset.MD3E || style == MarwoConfig.StylePreset.GLASS_MD3E

        val bgColor = Theme.getColor(Theme.key_dialogBackground)
        val textColor = Theme.getColor(Theme.key_dialogTextBlack)
        val subTextColor = Theme.getColor(Theme.key_dialogTextGray3)
        val accentColor = Theme.getColor(Theme.key_featuredStickers_addButton)
        val accentTextColor = Theme.getColor(Theme.key_featuredStickers_buttonText)

        val cornerDp = when (style) {
            MarwoConfig.StylePreset.TELEGRAM -> 14f
            MarwoConfig.StylePreset.BASE_MD3 -> 20f
            MarwoConfig.StylePreset.MD3E -> 26f
            MarwoConfig.StylePreset.GLASS_MD3E -> 28f
        }

        val sheet = BottomSheet(activity, false)
        sheet.setApplyBottomPadding(false)

        val root = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20f), dp(18f), dp(20f), dp(20f))
            background = GradientDrawable().apply {
                setColor(if (isGlass) ColorUtils.setAlphaComponent(bgColor, 238) else bgColor)
                cornerRadii = floatArrayOf(
                    dp(cornerDp).toFloat(), dp(cornerDp).toFloat(),
                    dp(cornerDp).toFloat(), dp(cornerDp).toFloat(),
                    0f, 0f, 0f, 0f
                )
                if (isGlass) {
                    setStroke(dp(1f), ColorUtils.setAlphaComponent(accentColor, 95))
                }
            }
        }

        // Top icon + title row
        val headerRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val iconBg = FrameLayout(activity).apply {
            background = GradientDrawable().apply {
                setColor(ColorUtils.setAlphaComponent(accentColor, if (isGlass) 45 else 28))
                cornerRadius = dp(if (isExpressive) 18f else 12f).toFloat()
                if (isGlass) {
                    setStroke(dp(1f), ColorUtils.setAlphaComponent(accentColor, 110))
                }
            }
        }
        val iconView = ImageView(activity).apply {
            setImageDrawable(ContextCompat.getDrawable(activity, R.drawable.ic_launcher_marwo_fg))
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        iconBg.addView(iconView, LayoutHelper.createFrame(48, 48, Gravity.CENTER))
        headerRow.addView(iconBg, LayoutHelper.createLinear(54, 54, 0f, 0f, 14f, 0f))

        val titleCol = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
        }
        val titleView = TextView(activity).apply {
            text = "Доступен ${info.name}"
            setTextColor(textColor)
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 19f)
            typeface = AndroidUtilities.bold()
        }
        val sizeMb = if (info.sizeBytes > 0) String.format("%.1f МБ", info.sizeBytes / (1024f * 1024f)) else "APK"
        val subtitleView = TextView(activity).apply {
            text = "Стиль: ${style.title} • Размер: $sizeMb"
            setTextColor(subTextColor)
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13f)
        }
        titleCol.addView(titleView)
        titleCol.addView(subtitleView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0f, 2f, 0f, 0f))
        headerRow.addView(titleCol, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f))
        root.addView(headerRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0f, 0f, 0f, 14f))

        // Release notes card
        val notesCard = ScrollView(activity).apply {
            background = GradientDrawable().apply {
                val cardTint = ColorUtils.blendARGB(bgColor, accentColor, if (isGlass) 0.14f else 0.07f)
                setColor(cardTint)
                cornerRadius = dp(if (isExpressive) 18f else 12f).toFloat()
                if (isGlass) {
                    setStroke(dp(1f), ColorUtils.setAlphaComponent(accentColor, 70))
                }
            }
            setPadding(dp(14f), dp(12f), dp(14f), dp(12f))
        }
        val notesText = TextView(activity).apply {
            text = info.notes.trim()
            setTextColor(textColor)
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
            setLineSpacing(dp(2f).toFloat(), 1.0f)
        }
        notesCard.addView(notesText)
        root.addView(notesCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 130, 0f, 0f, 0f, 14f))

        // Progress UI (hidden until download starts)
        val progressText = TextView(activity).apply {
            setTextColor(subTextColor)
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13f)
            gravity = Gravity.CENTER_HORIZONTAL
            visibility = View.GONE
        }
        val progressBar = ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = 0
            visibility = View.GONE
            progressDrawable.setTint(accentColor)
        }
        root.addView(progressText, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0f, 0f, 0f, 6f))
        root.addView(progressBar, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 10, 0f, 0f, 0f, 14f))

        // Action button
        val actionBtn = TextView(activity).apply {
            text = "Скачать и установить"
            setTextColor(accentTextColor)
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15f)
            typeface = AndroidUtilities.bold()
            gravity = Gravity.CENTER
            setPadding(dp(16f), dp(13f), dp(16f), dp(13f))
            background = GradientDrawable().apply {
                setColor(accentColor)
                cornerRadius = dp(if (isExpressive) 24f else 12f).toFloat()
            }
        }
        root.addView(actionBtn, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT))

        var downloading = false
        actionBtn.setOnClickListener {
            if (downloading) return@setOnClickListener
            downloading = true
            actionBtn.isEnabled = false
            actionBtn.alpha = 0.65f
            actionBtn.text = "Загрузка..."
            progressText.visibility = View.VISIBLE
            progressBar.visibility = View.VISIBLE
            progressText.text = "Подключение к GitHub..."

            Utilities.globalQueue.postRunnable {
                downloadAndInstall(activity, info, sheet, progressBar, progressText, actionBtn) {
                    downloading = false
                }
            }
        }

        sheet.setCustomView(root)
        sheet.show()
    }

    private fun downloadAndInstall(
        activity: Activity,
        info: ReleaseInfo,
        sheet: BottomSheet,
        progressBar: ProgressBar,
        progressText: TextView,
        actionBtn: TextView,
        onReset: () -> Unit
    ) {
        try {
            val dir = activity.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: activity.cacheDir
            val outFile = File(dir, info.apkName)
            val req = Request.Builder()
                .url(info.apkUrl)
                .header("User-Agent", "MarwoGram-Updater")
                .build()

            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful || resp.body == null) {
                    throw IllegalStateException("HTTP ${resp.code}")
                }
                val body = resp.body!!
                val total = if (body.contentLength() > 0) body.contentLength() else info.sizeBytes
                var downloaded = 0L
                val buf = ByteArray(16 * 1024)
                var lastUiUpdate = 0L

                body.byteStream().use { input ->
                    FileOutputStream(outFile).use { output ->
                        while (true) {
                            val read = input.read(buf)
                            if (read == -1) break
                            output.write(buf, 0, read)
                            downloaded += read
                            val now = System.currentTimeMillis()
                            if (now - lastUiUpdate > 80L) {
                                lastUiUpdate = now
                                val pct = if (total > 0) ((downloaded * 100L) / total).toInt().coerceIn(0, 100) else 0
                                val dlMb = downloaded / (1024f * 1024f)
                                val totMb = total / (1024f * 1024f)
                                AndroidUtilities.runOnUIThread {
                                    progressBar.progress = pct
                                    progressText.text = if (total > 0) {
                                        String.format("%.1f / %.1f МБ (%d%%)", dlMb, totMb, pct)
                                    } else {
                                        String.format("%.1f МБ загружено...", dlMb)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            AndroidUtilities.runOnUIThread {
                progressBar.progress = 100
                progressText.text = "Загрузка завершена! Запуск установки..."
                actionBtn.text = "Установить"
                actionBtn.isEnabled = true
                actionBtn.alpha = 1f
                onReset()

                try {
                    val uri: Uri = FileProvider.getUriForFile(
                        activity,
                        ApplicationLoader.getApplicationId() + ".provider",
                        outFile
                    )
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(uri, "application/vnd.android.package-archive")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    activity.startActivity(intent)
                    sheet.dismiss()
                } catch (e: Exception) {
                    FileLog.e(e)
                    BulletinFactory.global().createErrorBulletin("Разрешите установку из этого источника").show()
                }
            }
        } catch (e: Exception) {
            FileLog.e(e)
            AndroidUtilities.runOnUIThread {
                onReset()
                actionBtn.isEnabled = true
                actionBtn.alpha = 1f
                actionBtn.text = "Повторить загрузку"
                progressText.text = "Ошибка загрузки: ${e.message}"
            }
        }
    }
}
