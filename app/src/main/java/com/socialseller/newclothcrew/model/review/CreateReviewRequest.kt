package com.socialseller.newclothcrew.model.review

// Request model
data class CreateReviewRequest(
    val rating: String,
    val review: String
)

// Response model
data class CreateReviewResponse(
    val data: ReviewData
)

data class ReviewData(
    val id: Int,
    val rating: String,
    val review: String,
    val userID: Int,
    val updatedAt: String,
    val createdAt: String
)
