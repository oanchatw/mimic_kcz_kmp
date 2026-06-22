package com.kzc.mimic.model.response.announcement

import kotlinx.serialization.Serializable

@Serializable
data class AnnouncementVO(
    val id: Long? = null,
    val title: String? = null,
    val content: String? = null,
    val publishedAt: Long? = null,
    val isRead: Boolean? = null,
    val priority: Int? = null,
)

@Serializable
data class SiteNotificationVO(
    val id: Long? = null,
    val title: String? = null,
    val content: String? = null,
    val createdAt: Long? = null,
    val isRead: Boolean? = null,
    val type: Int? = null,
)

@Serializable
data class AnnouncementUnreadCountVO(
    val announcementUnread: Int? = null,
    val notificationUnread: Int? = null,
) {
    val total: Int get() = (announcementUnread ?: 0) + (notificationUnread ?: 0)
}
