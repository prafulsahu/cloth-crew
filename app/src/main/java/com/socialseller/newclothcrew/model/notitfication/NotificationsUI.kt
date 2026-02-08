package com.socialseller.newclothcrew.model.notitfication

data class NotificationsUI(
    val title: String,
    val body: String,
    val createdAt: String, // formatted date e.g. "18 Nov 2025, 01:48 PM"
    val originalDate: String, // original API date e.g. "2025-11-18T08:18:00.220Z"
    var isNew: Boolean = false
)
