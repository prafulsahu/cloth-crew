package com.socialseller.newclothcrew.model.plan

data class BuyPlanResponse(
    val data: Data
) {
    data class Data(
        val amount: Int,
        val amount_due: Int,
        val amount_paid: Int,
        val attempts: Int,
        val created_at: Long,
        val currency: String,
        val entity: String,
        val id: String,
        val notes: List<String>,
        val offer_id: String?,
        val receipt: String,
        val status: String
    )
}

data class BuyPlanRequest(
    val plan_id : Int
)

data class PremiumPlanFormRequest(
    val name: String,
    val type: String?=null,
    val category: String?=null,
    val address: String?=null,
    val city: String,
    val state: String,
    val pincode: String,
    val email:String,
    val phone:String,
    val website : String,
    val brandName : String,
    val instagramId:String,
    val service_type:String,
    val contact_number:String,
    val brand_email:String,
    val office_address:String,
    val gst: String?=null,
    val pan: String?=null,
    val cin_llpin: String?=null,
    val udyam_msme: String?=null,
    val register_certificate: Int?=null,
    val userId: Int
)

data class PremiumPlanFormResponse(
    val message: String,
    val data: PremiumPlanData
)

data class PremiumPlanData(
    val id: Int,
    val name: String,
    val type: String,
    val category: String,
    val address: String,
    val city: String,
    val state: String,
    val pincode: String,
    val gst: String?,
    val pan: String?,
    val cin_llpin: String?,
    val udyam_msme: String?,
    val register_certificate: Int?,
    val userId: Int,
    val updatedAt: String,
    val createdAt: String
)


