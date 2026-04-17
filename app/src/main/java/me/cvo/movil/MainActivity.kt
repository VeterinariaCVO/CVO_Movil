package me.cvo.movil


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.rememberNavController
import me.cvo.movil.navigation.AppNavGraph
import me.cvo.movil.ui.theme.Cvo_movilTheme  // ← AGREGA ESTA LÍNEA

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Cvo_movilTheme {
                val navController = rememberNavController()
                AppNavGraph(
                    navController = navController,
                    context       = applicationContext
                )
            }
        }
    }
}
