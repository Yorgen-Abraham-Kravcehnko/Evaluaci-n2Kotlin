package com.example.ev2rinconsur

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.ev2rinconsur.data.datastore.SessionManager
import com.example.ev2rinconsur.data.local.database.AppDatabase
import com.example.ev2rinconsur.data.remote.visitantes.BackendClient
import com.example.ev2rinconsur.data.repository.RegistroRepository
import com.example.ev2rinconsur.data.repository.UserRepository
import com.example.ev2rinconsur.navigation.AppNavigation
import com.example.ev2rinconsur.util.Vibrador
import com.example.ev2rinconsur.ui.theme.EV2RinconSurTheme
import com.example.ev2rinconsur.ui.viewmodel.AuthViewModel
import com.example.ev2rinconsur.ui.viewmodel.AuthViewModelFactory
import com.example.ev2rinconsur.ui.viewmodel.ConteoViewModel
import com.example.ev2rinconsur.ui.viewmodel.ConteoViewModelFactory
import com.example.ev2rinconsur.ui.viewmodel.FeriadosViewModel
import com.example.ev2rinconsur.ui.viewmodel.FeriadosViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDatabase.getInstance(applicationContext)
        val userRepository = UserRepository(db.userDao())
        val registroRepository = RegistroRepository(db.registroAccesoDao(), BackendClient.api)
        val sessionManager = SessionManager(applicationContext)
        val vibrador = Vibrador(applicationContext)

        setContent {
            EV2RinconSurTheme {
                val navController = rememberNavController()
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModelFactory(userRepository, sessionManager)
                )
                val conteoViewModel: ConteoViewModel = viewModel(
                    factory = ConteoViewModelFactory(registroRepository)
                )
                val feriadosViewModel: FeriadosViewModel = viewModel(
                    factory = FeriadosViewModelFactory()
                )

                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation(
                        navController = navController,
                        authViewModel = authViewModel,
                        conteoViewModel = conteoViewModel,
                        feriadosViewModel = feriadosViewModel,
                        vibrador = vibrador
                    )
                }
            }
        }
    }
}
