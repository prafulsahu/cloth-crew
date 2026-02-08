package com.socialseller.newclothcrew.model.profile

import com.socialseller.newclothcrew.model.login.Avatar

data class ProfileMeResponse(
    val data: Data
) {
    data class Data(
        val id: Int,
        val name: String,
        val email: String?,
        val confirmed: Boolean,
        val phone: String,
        val country_code: String,
        val wallet_balance: Double,
        val FCM_app_token: String?,
        val FCM_web_token: String?,
        val isPremium: Boolean,
        val otp: String?,
        val otp_expiration: String,
        val sign_in_bonus: Boolean,
        val storeRoleId: Int?,
        val storeId: Int?,
        val gst_Number: String?,
        val coins: Int,
        val isStore: Boolean,
        val createdAt: String,
        val updatedAt: String,
        val CartId: Int?,
        val RoleId: Int,
        val AvatarId: Int?,
//        val addresses: List<String>,
        val avatar: Avatar?,
        val measurements : Measurements?,
        val subscription: Subscription??
    )
}

data class Measurements(
    val id: Int,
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
    val userId: Double,
    val createdAt: String,
    val updatedAt: String
)

data class Subscription(
    val id: Int,
    val amount: String,
    val order_id: String,
    val payment_id: String,
    val purchaseType: String,
    val valid_from: String,
    val valid_to: String,
    val is_paid: Boolean,
    val status: String,
    val createdAt: String,
    val updatedAt: String,
    val StoreUserId: Int,
    val PlanId: Int,
    val plan: Plan
)

data class Plan(
    val id: Int,
    val name: String,
    val validity: Int,
    val price: String,
    val description: String,
    val premium_pricing: Boolean,
    val cod_allowed: Boolean,
    val prepaid_allowed: Boolean,
    val is_active: Boolean,
    val createdAt: String,
    val updatedAt: String
)
