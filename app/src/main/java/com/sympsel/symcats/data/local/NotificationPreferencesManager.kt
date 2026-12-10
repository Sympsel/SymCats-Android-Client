package com.sympsel.symcats.data.local

import android.content.Context
import androidx.core.content.edit

/**
 * 通知偏好
 */
data class NotificationPreferences(
    val applicationUpdates: Boolean = true, // 应用更新通知
    val consultationReplies: Boolean = true, // 咨询回复通知
    val announcements: Boolean = true // 公告通知
)

/**
 * 通知偏好管理器
 */
class NotificationPreferencesManager(context: Context) {
    private val preferences = context.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )

    /**
     *
     * 加载用户配置，若没有则生成配置
     */
    fun load(): NotificationPreferences = NotificationPreferences(
        applicationUpdates = preferences.getBoolean(
            KEY_APPLICATION_UPDATES,
            true
        ),
        consultationReplies = preferences.getBoolean(
            KEY_CONSULTATION_REPLIES,
            true
        ),
        announcements = preferences.getBoolean(KEY_ANNOUNCEMENTS, true)
    )

    /**
     * 保存用户设置，保存到Android系统目录
     * "/data/data/com.sympsel.symcats/shared_prefs/"
     */
    fun save(value: NotificationPreferences) {
        preferences.edit {
            putBoolean(KEY_APPLICATION_UPDATES, value.applicationUpdates)
            putBoolean(KEY_CONSULTATION_REPLIES, value.consultationReplies)
            putBoolean(KEY_ANNOUNCEMENTS, value.announcements)
        }
    }

    private companion object {
        // 配置文件名，只有第一次执行 edit().put...apply()/commit() 时才会真正落盘
        const val PREFERENCES_NAME = "symcats_notification_preferences"
        const val KEY_APPLICATION_UPDATES = "application_updates"
        const val KEY_CONSULTATION_REPLIES = "consultation_replies"
        const val KEY_ANNOUNCEMENTS = "announcements"
    }
}
