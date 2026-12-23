package com.rm.mybillingportal.data.model

data class User(
    val id: String,
    val login: String,
    val name: String,
    val balance: Double,
    val tariff: String,
    val nextBillingDate: String
)