package com.rm.mybillingportal.data.repository

import com.rm.mybillingportal.data.api.BillingApi
import com.rm.mybillingportal.data.api.MockBillingApi
import com.rm.mybillingportal.data.model.User

class BillingRepository(
    private val api: BillingApi = MockBillingApi()
) {
    suspend fun login(login: String, password: String): Result<User> {
        return api.login(login, password)
    }
}