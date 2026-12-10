package com.sympsel.symcats.data.local

import android.content.Context
import androidx.core.content.edit

/**
 * “我的”页面使用的本地通知开关集合。
 */
data class NotificationPreferences(
    val applicationUpdates: Boolean = true,
    val consultationReplies: Boolean = true,
    val announcements: Boolean = true
)

/**
 * 持久化通知偏好设置。
 */
class NotificationPreferencesManager(context: Context) {
    private val preferences = context.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )

    /**
     * 加载用户配置；尚未保存时返回全部开启的默认值。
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
     * 将通知开关异步写入应用私有 SharedPreferences。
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
