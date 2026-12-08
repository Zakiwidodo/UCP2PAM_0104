package com.example.ucp2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2.data.local.TokenManager
import com.example.ucp2.ui.navigation.AppNavigation
import com.example.ucp2.ui.navigation.Route
import com.example.ucp2.viewmodel.AuthViewModel
import com.example.ucp2.viewmodel.KatalogViewModel
import com.example.ucp2.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val tokenManager = TokenManager(applicationContext)
        val factory = ViewModelFactory(tokenManager)

        setContent {
            MaterialTheme {
                val authVm: AuthViewModel = viewModel(factory = factory)
                val katalogVm: KatalogViewModel = viewModel(factory = factory)

                val loggedIn = authVm.isLoggedIn
                if (loggedIn == null) {
                    // Masih mengecek token di DataStore
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    val startDestination = if (loggedIn) Route.Home.path else Route.Login.path
                    AppNavigation(startDestination, authVm, katalogVm)
                }
            }
        }
    }
}