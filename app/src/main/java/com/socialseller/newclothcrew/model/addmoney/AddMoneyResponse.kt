package com.socialseller.newclothcrew.model.addmoney

data class AddMoneyResponse(
    val success: Boolean,
    val message: String,
    val request: Request
)

data class Request(
    val status: String,
    val id: Int,
    val amount: String,
    val screenshot: Int,
    val StoreUserId: Int,
    val updatedAt: String,
    val createdAt: String,
    val remark: String?,
    val reviewed_by: String?,
    val reviewed_at: String?
)

data class AddMoneyRequest(
    val amount : Int,
    val screenshot : Int
)
