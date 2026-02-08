package com.socialseller.newclothcrew.model.login

// VerifyOtpResponse.kt
data class VerifyOtpResponse(
    val data: VerifyOtpData
)

data class VerifyOtpData(
    val jwt: String,
    val user: User
)
