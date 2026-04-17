package me.cvo.movil.navigation

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import me.cvo.movil.data.local.SessionManager
import me.cvo.movil.data.remote.RetrofitClient
import me.cvo.movil.data.remote.api.AuthApi
import me.cvo.movil.data.repository.AuthRepository
import me.cvo.movil.ui.auth.login.LoginScreen
import me.cvo.movil.ui.auth.login.LoginViewModel
import me.cvo.movil.ui.auth.register.RegisterScreen
import me.cvo.movil.ui.auth.register.RegisterViewModel
import me.cvo.movil.ui.home.AdminHomeScreen
import me.cvo.movil.ui.home.ClientHomeScreen
import me.cvo.movil.ui.home.ReceptionHomeScreen
import me.cvo.movil.ui.home.VetHomeScreen
import me.cvo.movil.ui.splash.SplashScreen
import me.cvo.movil.util.RoleRoutes
import kotlinx.coroutines.runBlocking

@Composable
fun AppNavGraph(
    navController: NavHostController,
    context: Context
) {
    val sessionManager = remember { SessionManager(context) }

    val retrofit = remember {
        RetrofitClient.create {
            runBlocking { sessionManager.getToken() }
        }
    }

    val authApi = remember {
        retrofit.create(AuthApi::class.java)
    }

    val authRepository = remember {
        AuthRepository(authApi, sessionManager)
    }

    val loginViewModel = remember {
        LoginViewModel(authRepository)
    }

    val registerViewModel = remember {
        RegisterViewModel(authRepository)
    }

    NavHost(
        navController = navController,
        startDestination = AppDestinations.SPLASH
    ) {
        composable(AppDestinations.SPLASH) {
            LaunchedEffect(Unit) {
                val token = authRepository.getSavedToken()
                val roleId = authRepository.getSavedRoleId()

                val nextRoute = if (!token.isNullOrBlank() && roleId != null) {
                    RoleRoutes.fromRole(roleId)
                } else {
                    AppDestinations.LOGIN
                }

                navController.navigate(nextRoute) {
                    popUpTo(AppDestinations.SPLASH) { inclusive = true }
                }
            }

            SplashScreen()
        }

        composable(AppDestinations.LOGIN) {
            LoginScreen(
                viewModel = loginViewModel,
                onNavigateToRegister = {
                    navController.navigate(AppDestinations.REGISTER)
                },
                onLoginSuccess = { roleId ->
                    navController.navigate(RoleRoutes.fromRole(roleId)) {
                        popUpTo(AppDestinations.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(AppDestinations.REGISTER) {
            RegisterScreen(
                viewModel = registerViewModel,
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(AppDestinations.ADMIN_HOME) {
            AdminHomeScreen(
                onLogout = {
                    navController.navigate(AppDestinations.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                authRepository = authRepository
            )
        }

        composable(AppDestinations.RECEPCION_HOME) {
            ReceptionHomeScreen(
                onLogout = {
                    navController.navigate(AppDestinations.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                authRepository = authRepository
            )
        }

        composable(AppDestinations.CLIENT_HOME) {
            ClientHomeScreen(
                onLogout = {
                    navController.navigate(AppDestinations.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                authRepository = authRepository
            )
        }

        composable(AppDestinations.VET_HOME) {
            VetHomeScreen(
                onLogout = {
                    navController.navigate(AppDestinations.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                authRepository = authRepository
            )
        }
    }
}