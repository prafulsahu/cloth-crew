package com.socialseller.newclothcrew.model.login

data class UpdateProfileRequest(
    val AvatarId: Int,
    val name: String,
    val phone: String
)
