package com.socialseller.newclothcrew.model.buynow

data class BuyNowResponse(
    val data: BuyNowData
)

data class BuyNowData(
    val id: String,
    val order_id: Int,
    val amount : Int,
    val currency : String,
)

