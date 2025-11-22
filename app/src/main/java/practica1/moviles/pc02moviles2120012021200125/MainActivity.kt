package practica1.moviles.pc02moviles2120012021200125

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import practica1.moviles.pc02moviles2120012021200125.ui.screens.ConverterScreen
import practica1.moviles.pc02moviles2120012021200125.ui.screens.LoginScreen
import practica1.moviles.pc02moviles2120012021200125.ui.theme.PC02Moviles2120012021200125Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PC02Moviles2120012021200125Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val firebaseAuth = FirebaseAuth.getInstance()
                    val startDestination = if (firebaseAuth.currentUser != null) "converter" else "login"

                    NavHost(navController = navController, startDestination = startDestination) {
                        composable("login") {
                            LoginScreen(onLoginSuccess = {
                                navController.navigate("converter") {
                                    // Remove the login screen from the back stack
                                    popUpTo("login") { inclusive = true }
                                }
                            })
                        }
                        composable("converter") {
                            ConverterScreen(navController = navController)
                        }
                    }
                }
            }
        }
    }
}
