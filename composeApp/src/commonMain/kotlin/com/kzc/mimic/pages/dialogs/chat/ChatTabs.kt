package com.kzc.mimic.pages.dialogs.chat

/** 對應 Flutter `ChatTab` — 左欄 top tab：聯絡人 / 聊天清單。 */
enum class ChatTab(val label: String) {
    contacts("Contacts"),
    chatList("Chats"),
}

/** 對應 Flutter `ChatRole` — 訊息發送者角色（系統 / 對方 / 自己）。 */
enum class ChatRole { system, peer, self }

/** 對應 Flutter `ChatChannel` — 訊息頻道（系統 / 客服 / 群組 / 1:1）。 */
enum class ChatChannel { system, customerService, group, peer }

/** 對應 Flutter `MessageStatus` — 樂觀更新 + WS echo 對齊用。 */
enum class MessageStatus { pending, sent, failed }
