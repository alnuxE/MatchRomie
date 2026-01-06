package com.example.proyecto.View

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.proyecto.ViewModel.RegisterState
import com.example.proyecto.ViewModel.RegisterViewModel

@Composable
fun RegisterView(navController: NavController, viewModel: RegisterViewModel) {
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    val bgWhite = Color(0xFFFFFFFF)
    val textBlack = Color(0xFF000000)
    val borderLight = Color(0xFFE5E5E5)
    val secondaryText = Color(0xFF666666)


    LaunchedEffect(viewModel.state) {
        when(val currentState = viewModel.state) {
            is RegisterState.Success -> {
                // Al registrarse, Firebase inicia sesión automáticamente, así que vamos al Home
                navController.navigate("Login") {
                    // Limpiamos la pila para que no pueda volver al registro o login
                    popUpTo("Login") { inclusive = true }
                }
                viewModel.resetState()
            }
            is RegisterState.Error -> {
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
        Text(text = "Crea tu cuenta", color = secondaryText, fontSize = 16.sp)

        Spacer(modifier = Modifier.height(30.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            shape = RoundedCornerShape(28.dp),
            placeholder = { Text("Nombre completo", color = secondaryText) },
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
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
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

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            shape = RoundedCornerShape(28.dp),
            placeholder = { Text("Confirmar contraseña", color = secondaryText) },
            visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                    Icon(
                        imageVector = if (confirmPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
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

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {  viewModel.register(email, password, confirmPassword) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = textBlack, contentColor = bgWhite)
        ) {
            Text(text = "Registrarme", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(32.dp))

        // --- VOLVER AL LOGIN ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "¿Ya tienes cuenta?", color = secondaryText, fontSize = 14.sp)
            Text(
                text = " Inicia sesión",
                color = textBlack,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.clickable { navController.popBackStack() }
            )
        }
    }
}