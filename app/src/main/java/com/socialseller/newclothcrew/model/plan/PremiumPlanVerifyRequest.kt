package com.socialseller.newclothcrew.model.plan

data class PremiumPlanVerifyRequest(
    val razorpay_signature : String = "",
    val razorpay_payment_id : String = "",
    val razorpay_order_id : String = "",
    val bookingId : Int? = 0

)

data class PremiumPlanVerifyResponse(
    val is_paid: Boolean,
    val payment_id: String,
    val status : String
)
