package com.socialseller.newclothcrew.model.orderdetails

data class CancelOrderResponse(
    val message: String
)

data class CancelOrderRequest(
    val cancel_reason:String
)
