package com.socialseller.newclothcrew.model.plan

data class PlanPhotoResponse(
    val message: String,
    val data: PlanPhotoData
)

data class PlanPhotoData(
    val id: Int,
    val image: Int,
    val logo: Int,
    val createdAt: String,
    val updatedAt: String,
    val planphoto: PlanPhoto,
    val planphotologo: PlanPhoto
)

data class PlanPhoto(
    val id: Int,
    val url: String
)

