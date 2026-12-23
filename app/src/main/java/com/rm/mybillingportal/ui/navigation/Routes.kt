package com.rm.mybillingportal.ui.navigation

/**
 * Sealed class для маршрутов навигации.
 * Sealed — значит, все наследники определены в этом файле.
 * Компилятор знает полный список маршрутов и может проверить exhaustiveness.
 */
sealed class Routes(val route: String) {
    // Экран логина — без параметров
    object Login : Routes("login")

    // Экран дашборда — принимает userId как параметр
    // {userId} — это placeholder, который заменится на реальное значение
    object Dashboard : Routes("dashboard/{userId}") {
        // Функция для создания маршрута с конкретным userId
        fun createRoute(userId: String): String {
            return "dashboard/$userId"
        }
    }
}