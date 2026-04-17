package me.cvo.movil.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.cvo.movil.data.repository.AuthRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceptionHomeScreen(
    authRepository: AuthRepository,
    onLogout: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var userName by remember { mutableStateOf("Usuario") }

    // 🔹 Cargar nombre del usuario desde DataStore
    LaunchedEffect(Unit) {
        userName = authRepository.getUserName() ?: "Usuario"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Panel Recepcion")
                },
                actions = {
                    TextButton(
                        onClick = {
                            scope.launch {
                                authRepository.logout()
                                onLogout()
                            }
                        }
                    ) {
                        Text("Cerrar sesión")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {

            Text(
                text = "Hola, $userName ",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Bienvenido a la app de Veterinaria del Oriente")

            Spacer(modifier = Modifier.height(24.dp))

            // 🔹 Aquí luego metes módulos reales
            Card(
                modifier = Modifier.fillMaxSize(),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text("Aquí irán tus funcionalidades ")
                }
            }
        }
    }
}