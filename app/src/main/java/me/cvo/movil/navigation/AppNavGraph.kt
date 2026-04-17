package me.cvo.movil.navigation

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import kotlinx.coroutines.runBlocking
import me.cvo.movil.data.local.SessionManager
import me.cvo.movil.data.remote.RetrofitClient
import me.cvo.movil.data.remote.api.AppointmentApi
import me.cvo.movil.data.remote.api.AuthApi
import me.cvo.movil.data.remote.api.PetApi
import me.cvo.movil.data.repository.AppointmentRepository
import me.cvo.movil.data.repository.AuthRepository
import me.cvo.movil.data.repository.PetRepository
import me.cvo.movil.ui.auth.login.LoginScreen
import me.cvo.movil.ui.auth.login.LoginViewModel
import me.cvo.movil.ui.auth.register.RegisterScreen
import me.cvo.movil.ui.auth.register.RegisterViewModel
import me.cvo.movil.ui.home.ClientHomeScreen
import me.cvo.movil.ui.home.client.ClientViewModel
import me.cvo.movil.ui.splash.SplashScreen
import me.cvo.movil.util.RoleRoutes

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

    // APIs
    val authApi        = remember { retrofit.create(AuthApi::class.java) }
    val petApi         = remember { retrofit.create(PetApi::class.java) }
    val appointmentApi = remember { retrofit.create(AppointmentApi::class.java) }

    // Repositories
    val authRepository        = remember { AuthRepository(authApi, sessionManager) }
    val petRepository         = remember { PetRepository(petApi) }
    val appointmentRepository = remember { AppointmentRepository(appointmentApi) }

    // ViewModels compartidos
    val loginViewModel    = remember { LoginViewModel(authRepository) }
    val registerViewModel = remember { RegisterViewModel(authRepository) }

    NavHost(
        navController  = navController,
        startDestination = AppDestinations.SPLASH
    ) {

        // ── Splash ─────────────────────────────────────────────
        composable(AppDestinations.SPLASH) {
            LaunchedEffect(Unit) {
                val token  = authRepository.getSavedToken()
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

        // ── Login ──────────────────────────────────────────────
        composable(AppDestinations.LOGIN) {
            LoginScreen(
                viewModel           = loginViewModel,
                onNavigateToRegister = {
                    navController.navigate(AppDestinations.REGISTER)
                },
                onLoginSuccess      = { roleId ->
                    navController.navigate(RoleRoutes.fromRole(roleId)) {
                        popUpTo(AppDestinations.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        // ── Register ───────────────────────────────────────────
        composable(AppDestinations.REGISTER) {
            RegisterScreen(
                viewModel         = registerViewModel,
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        // ── Cliente (role 3) ───────────────────────────────────
        composable(AppDestinations.CLIENT_HOME) {
            val clientViewModel = remember {
                ClientViewModel(
                    appointmentRepository = appointmentRepository,
                    petRepository         = petRepository,
                    sessionManager        = sessionManager
                )
            }

            ClientHomeScreen(
                viewModel = clientViewModel,
                onLogout  = {
                    // Limpiar sesión y volver al login
                    runBlocking { authRepository.logout() }
                    navController.navigate(AppDestinations.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}