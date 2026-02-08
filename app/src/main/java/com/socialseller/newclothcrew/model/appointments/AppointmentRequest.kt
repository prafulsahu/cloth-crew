package com.socialseller.newclothcrew.model.appointments

data class AppointmentRequest(
    val date: String,
    val time: String,
    val userId : Int
)

data class AppointmentResponse(
    val message:String,
    val data : Appointment
)

data class Appointment(
    val id : Int,
    val date : String,
    val time : String,
    val userId : Int,
    val status: String,
)
