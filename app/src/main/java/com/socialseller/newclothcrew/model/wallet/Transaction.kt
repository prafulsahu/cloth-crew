package com.socialseller.newclothcrew.model.wallet

data class Transaction(
    val type: String,   // "credit" or "debit"
    val title: String,
    val description: String,
    val date: String,
    val amount: Int
)
