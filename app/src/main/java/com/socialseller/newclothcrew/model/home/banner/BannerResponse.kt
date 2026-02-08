package com.socialseller.newclothcrew.model.home.banner

data class BannerResponse(
    val data: List<Banner>
)

data class Banner(
    val id: Int,
    val action: String,
    val type: String,
    val data: String,
    val createdAt: String,
    val updatedAt: String,
    val MobileThumbnailId: Int,
    val DesktopThumbnailId: Int,
    val mobile_thumbnail: Thumbnail,
    val desktop_thumbnail: Thumbnail
)

data class Thumbnail(
    val id: Int,
    val name: String,
    val path: String?,
    val url: String,
    val width: Int?,
    val height: Int?,
    val size: Float?,
    val formats: Any?,
    val createdAt: String,
    val updatedAt: String
)
