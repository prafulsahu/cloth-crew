package com.socialseller.newclothcrew.model.globalbrand

data class StoreDataResponse(
    val data: StoreData
)

data class StoreData(
    val id: Int,
    val name: String?,
    val tagline: String?,
    val whatsapp_number: String?,
    val calling_number: String?,
    val email: String?,
    val about_us: String?,
    val address: String?,
    val instagarm: String?,
    val facebook: String?,
    val youtube: String?,
    val store_address: String?,
    val createdAt: String?,
    val updatedAt: String?,
    val UserId: Int?,
    val logo_dark: MediaFile?,
    val logo_light: MediaFile?,
    val favicon: MediaFile?,
    val homescreen_logo: MediaFile?
)

data class MediaFile(
    val id: Int?,
    val name: String?,
    val path: String?,
    val url: String?,
    val width: Int?,
    val height: Int?,
    val size: Double?,
    val formats: String?,
    val createdAt: String?,
    val updatedAt: String?
)
