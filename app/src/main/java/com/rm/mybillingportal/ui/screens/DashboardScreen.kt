package com.rm.mybillingportal.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rm.mybillingportal.data.model.User

@Composable
fun DashboardScreen(
    userId: String,
    onLogout: () -> Unit
) {
    var user by remember { mutableStateOf<User?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Мок-данные пользователей (в реальном приложении — запрос к API)
    val mockUsers = mapOf(
        "1" to User("1", "user123", "Иван Петров", 450.50, "Безлимит+", "2026-12-25"),
        "2" to User("2", "admin", "Администратор", 1200.00, "Премиум", "2027-01-15")
    )

    // Загружаем данные при первом показе
    LaunchedEffect(userId) {
        isLoading = true
        errorMessage = null

        // Проверяем, что userId не пустой
        if (userId.isBlank()) {
            errorMessage = "Неверный userId: пустая строка"
            isLoading = false
            return@LaunchedEffect
        }

        kotlinx.coroutines.delay(500)

        user = mockUsers[userId]
        if (user == null) {
            errorMessage = "Пользователь не найден (userId: $userId)"
        }
        isLoading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        // Заголовок
        Text(
            text = "Личный кабинет",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        if (isLoading) {
            // Показываем загрузку
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (errorMessage != null) {
            // Показываем ошибку
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Ошибка",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        } else {
            // Показываем данные пользователя
            user?.let { currentUser ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Добро пожаловать, ${currentUser.name}!",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Тариф: ${currentUser.tariff}", style = MaterialTheme.typography.bodyLarge)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Баланс: ${currentUser.balance} ₽", style = MaterialTheme.typography.bodyLarge)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Следующий расчёт: ${currentUser.nextBillingDate}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Кнопка выхода — всегда видна
        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Выйти")
        }
    }
}