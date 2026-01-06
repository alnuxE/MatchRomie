package com.example.proyecto.Navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.proyecto.View.DetallesView
import com.example.proyecto.View.HomeView
import com.example.proyecto.View.LoginViewModel
import com.example.proyecto.View.MisDepartamentosView
import com.example.proyecto.View.PerfilView
import com.example.proyecto.View.RegisterView
import com.example.proyecto.ViewModel.DetallesViewModel
import com.example.proyecto.ViewModel.HomeViewModel
import com.example.proyecto.ViewModel.LoginView
import com.example.proyecto.ViewModel.MisDepartamentosViewModel
import com.example.proyecto.ViewModel.PerfilViewModel
import com.example.proyecto.ViewModel.RegisterViewModel
import com.google.firebase.auth.FirebaseAuth


@Composable
fun NavManager(){
    val navController = rememberNavController()
    val auth = FirebaseAuth.getInstance()
    val user = auth.currentUser
    val startDestination = if (user != null) "Home" else "Login"

    NavHost(navController = navController, startDestination = startDestination) {

        composable("Login") {
            val viewModel: LoginViewModel = viewModel()
            LoginView(navController, viewModel)
        }

        composable("Register") {
            val registerViewModel: RegisterViewModel = viewModel()
            RegisterView(navController, registerViewModel)
        }

        composable ("Home"){
            val homeViewModel: HomeViewModel = viewModel()
            HomeView(navController, homeViewModel)
        }

        // Definimos la ruta con el argumento
        composable(
            route = "detalles/{depId}",
            arguments = listOf(navArgument("depId") { type = NavType.StringType })
        ) { backStackEntry ->
            val depId = backStackEntry.arguments?.getString("depId") ?: ""

            // Obtenemos el ViewModel asociado a esta navegación
            val viewModel: DetallesViewModel = viewModel()

            DetallesView(navController, depId, viewModel)
        }

        composable("MisDepartamentos") {
            val misDepartamentosViewModel: MisDepartamentosViewModel = viewModel()
            MisDepartamentosView(navController, misDepartamentosViewModel)
        }

        composable("Perfil") {
            val perfilViewModel: PerfilViewModel = viewModel()
            PerfilView(navController, perfilViewModel)
        }

    }
}