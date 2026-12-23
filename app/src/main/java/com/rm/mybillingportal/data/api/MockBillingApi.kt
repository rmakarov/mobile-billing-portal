package com.rm.mybillingportal.data.api

import com.rm.mybillingportal.data.model.User
import kotlinx.coroutines.delay

interface BillingApi {
    suspend fun login(login: String, password: String): Result<User>
}

class MockBillingApi : BillingApi {
    // Фейковые пользователи
    private val users = mapOf(
        "user123" to User(
            id = "1",
            login = "user123",
            name = "Иван Петров",
            balance = 450.50,
            tariff = "Безлимит+",
            nextBillingDate = "2026-12-25"
        ),
        "admin" to User(
            id = "2",
            login = "admin",
            name = "Администратор",
            balance = 1200.00,
            tariff = "Премиум",
            nextBillingDate = "2027-01-15"
        )
    )

    override suspend fun login(login: String, password: String): Result<User> {
        delay(1000) // Имитация сетевого запроса

        return if (users.containsKey(login) && password == "12345") {
            Result.success(users[login]!!)
        } else {
            Result.failure(Exception("Неверный логин или пароль"))
        }
    }
}