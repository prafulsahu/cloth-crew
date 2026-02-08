package com.socialseller.newclothcrew.model.measurement

data class MeasurementResponse(
    val success: Boolean,
    val data: MeasurementData
)

data class MeasurementData(
    val id: Int,
    val userId: Int,
    val gender: String,
    val armpit: Double,
    val chest: Double,
    val sleeveLength: Double,
    val hips: Double,
    val thigh: Double,
    val ankle: Double,
    val shoulder: Double,
    val biceps: Double,
    val waist: Double,
    val outsideLeg: Double,
    val updatedAt: String,
    val createdAt: String
)

data class MeasurementRequest(
    val userId: Int?= null,
    val gender: String,
    val armpit: Double,
    val chest: Double,
    val sleeveLength: Double,
    val hips: Double,
    val thigh: Double,
    val ankle: Double,
    val shoulder: Double,
    val biceps: Double,
    val waist: Double,
    val outsideLeg: Double
)



