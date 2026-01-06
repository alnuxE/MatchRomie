package com.example.proyecto.ViewModel

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.proyecto.View.LoginState
import com.example.proyecto.View.LoginViewModel

@Composable
fun LoginView(navController: NavController, viewModel: LoginViewModel) {

    val context = LocalContext.current
    val activity = LocalActivity.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    // --- PALETA LIGHT MODE ---
    val bgWhite = Color(0xFFFFFFFF)
    val bgOffWhite = Color(0xFFFAFAFA) // Gris casi blanco para los botones sociales
    val textBlack = Color(0xFF000000)
    val borderLight = Color(0xFFE5E5E5)
    val secondaryText = Color(0xFF666666)

    LaunchedEffect(viewModel.state) {
        when(val currentState = viewModel.state) {
            is LoginState.Success -> {
                navController.navigate("Home") {
                    popUpTo("Login") { inclusive = true }
                }
                viewModel.resetState()
            }
            is LoginState.Error -> {
                Toast.makeText(context, currentState.message, Toast.LENGTH_SHORT).show()
            }
            else -> { /* Nada */ }
        }
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgWhite)
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .background(textBlack, shape = RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("M", color = bgWhite, fontSize = 30.sp, fontWeight = FontWeight.Black)
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(text = "Match Romie", color = textBlack, fontSize = 32.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(40.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            shape = RoundedCornerShape(28.dp),
            placeholder = { Text("Email", color = secondaryText) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = textBlack,
                unfocusedBorderColor = borderLight,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedTextColor = textBlack,
                unfocusedTextColor = textBlack
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            shape = RoundedCornerShape(28.dp),
            placeholder = { Text("Contraseña", color = secondaryText) },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = null,
                        tint = secondaryText
                    )
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = textBlack,
                unfocusedBorderColor = borderLight,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedTextColor = textBlack,
                unfocusedTextColor = textBlack
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { viewModel.login(email, password)  },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = textBlack, contentColor = bgWhite)
        ) {
            Text(text = "Continuar con Email", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- DIVISOR ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = borderLight)
            Text(text = " o ", color = secondaryText, modifier = Modifier.padding(horizontal = 16.dp), fontSize = 12.sp)
            HorizontalDivider(modifier = Modifier.weight(1f), color = borderLight)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SocialButton(
                modifier = Modifier.weight(1f),
                iconName = "Google",
                backgroundColor = bgOffWhite
            ) {
                viewModel.loginWithGoogle(
                    context = context,
                    webClientId = "745394593948-ndu92lgk8n1f7intno8o02d9ipn3cnam.apps.googleusercontent.com"
                )
            }

            SocialButton(
                modifier = Modifier.weight(1f),
                iconName = "GitHub",
                backgroundColor = bgOffWhite
            ) {
                activity?.let {
                    viewModel.loginWithGitHub(it)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        TextButton(onClick = { navController.navigate("Register") }) {
            Text(text = "¿No tienes cuenta? Regístrate", color = textBlack, fontSize = 14.sp)
        }
    }
}

@Composable
fun SocialButton(
    iconName: String,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    // Usamos Surface para manejar la elevación y sombra de forma limpia
    Surface(
        modifier = modifier
            .height(56.dp)
            .shadow(elevation = 4.dp, shape = RoundedCornerShape(28.dp)), // Aquí está la sombra
        shape = RoundedCornerShape(28.dp),
        color = backgroundColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = iconName,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
        }
    }
}