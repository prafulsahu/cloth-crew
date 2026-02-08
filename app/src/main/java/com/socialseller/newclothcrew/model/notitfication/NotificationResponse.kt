package com.socialseller.newclothcrew.model.notitfication

data class NotificationResponse(
    val data: List<NotificationData>
)

data class NotificationData(
    val id: Int,
    val title: String,
    val description: String,
    val userId: Int,
    val createdAt: String,
    val updatedAt: String
)

