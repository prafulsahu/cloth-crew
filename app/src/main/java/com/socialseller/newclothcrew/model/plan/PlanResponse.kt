package com.socialseller.newclothcrew.model.plan

data class PlanResponse(
    val data: List<PlanData>,
    val meta: Meta
) {
    data class PlanData(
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
        val updatedAt: String,
        val subscriptions: String
    )

    data class Meta(
        val pagination: Pagination
    )

    data class Pagination(
        val page: Int,
        val pageSize: Int,
        val pageCount: Int,
        val total: Int
    )
}