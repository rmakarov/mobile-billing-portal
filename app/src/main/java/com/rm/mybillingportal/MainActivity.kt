package com.rm.mybillingportal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rm.mybillingportal.data.repository.AuthRepository
import com.rm.mybillingportal.ui.navigation.Routes
import com.rm.mybillingportal.ui.screens.DashboardScreen
import com.rm.mybillingportal.ui.screens.LoginScreen
import com.rm.mybillingportal.ui.theme.MyBillingPortalTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Modifier
import com.rm.mybillingportal.ui.screens.LoginViewModelFactory
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyBillingPortalTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val authRepository = remember { AuthRepository(context) }
    val navController = rememberNavController()

    // Состояние: загружается ли начальная проверка сессии
    var isCheckingSession by remember { mutableStateOf(true) }
    // Состояние: есть ли активная сессия
    var isLoggedIn by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    // При первом запуске проверяем сессию
    LaunchedEffect(Unit) {
        authRepository.isLoggedIn.collectLatest { userId ->
            // Проверяем, что userId не null И не пустой
            isLoggedIn = !userId.isNullOrBlank()
            isCheckingSession = false

            if (isLoggedIn && navController.currentDestination?.route == Routes.Login.route) {
                navController.navigate(Routes.Dashboard.createRoute(userId!!)) {
                    popUpTo(Routes.Login.route) { inclusive = true }
                }
            }
        }
    }

    if (isCheckingSession) {
        // Показываем загрузку, пока проверяем сессию
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        // Навигация между экранами
        NavHost(
            navController = navController,
            startDestination = if (isLoggedIn) Routes.Dashboard.route else Routes.Login.route
        ) {
            composable(Routes.Login.route) {
                LoginScreen(
                    onLoginSuccess = { userId ->
                        // После успешного входа переходим на дашборд
                        navController.navigate(Routes.Dashboard.createRoute(userId)) {
                            // Очищаем back stack — нельзя вернуться на логин кнопкой "назад"
                            popUpTo(Routes.Login.route) { inclusive = true }
                        }
                    },
                    viewModel = viewModel(
                        factory = LoginViewModelFactory(authRepository)
                    )
                )
            }

            composable(Routes.Dashboard.route) { backStackEntry ->
                // Извлекаем userId из аргументов маршрута
                val userId = backStackEntry.arguments?.getString("userId") ?: ""
                DashboardScreen(
                    userId = userId,
                    onLogout = {
                        coroutineScope.launch {
                            authRepository.clearSession()
                            isLoggedIn = false
                            // Переходим на логин и очищаем back stack
                            navController.navigate(Routes.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                )
            }
        }
    }
}