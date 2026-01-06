package com.example.proyecto.View

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.proyecto.ViewModel.DetallesViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DetallesView(
    navController: NavController,
    depId: String,
    viewModel: DetallesViewModel
) {
    LaunchedEffect(depId) {
        viewModel.getDepartamentoById(depId)
    }

    val depto = viewModel.departamento

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Detalles de Propiedad",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Black
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Regresar",
                            tint = Color.Black
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        if (depto == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.Black)
            }
        } else {
            // 3. Cuando los datos llegan de Firebase, mostramos la UI estilo Next.js
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .background(Color.White)
            ) {
                // --- SECCIÓN 1: Imagen Principal ---
                // --- SECCIÓN 1: Imagen Principal ---
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .background(Color(0xFFF3F4F6)) // Gris Vercel
                ) {
                    if (!depto.imagenPath.isNullOrEmpty()) {
                        // Carga la imagen real desde el path guardado en local
                        AsyncImage(
                            model = depto.imagenPath,
                            contentDescription = "Imagen de la propiedad",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop // Llena el contenedor sin deformar
                        )
                    } else {
                        // Si no hay path (null o vacío), muestra el icono por defecto
                        Icon(
                            imageVector = Icons.Outlined.Image,
                            contentDescription = null,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(48.dp),
                            tint = Color.LightGray
                        )
                    }
                }

                // --- SECCIÓN 2: Información Principal ---
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "Departamento en Renta",
                        color = Color(0xFF666666),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = depto.direccion, // "avenida reforma 22"
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                        lineHeight = 34.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Precio Badge
                    Surface(
                        color = Color.Black,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = depto.precio, // "155k"
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 24.dp),
                        color = Color(0xFFEEEEEE)
                    )

                    // --- SECCIÓN 3: Características (Filtradas por Booleanos) ---
                    Text(
                        "Servicios e Instalaciones",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // FlowRow hace que las tarjetas se acomoden automáticamente
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        maxItemsInEachRow = 3
                    ) {
                        // Aquí evaluamos los booleanos de tu base de datos
                        if (depto.amueblado) {
                            FeatureCard(icon = Icons.Default.Chair, text = "Amueblado")
                        }
                        if (depto.mascotas) {
                            FeatureCard(icon = Icons.Default.Pets, text = "Mascotas")
                        }
                        if (depto.servicios) {
                            FeatureCard(icon = Icons.Default.FlashOn, text = "Servicios")
                        }

                        // Si ninguno es verdadero, mostramos un mensaje sutil
                        if (!depto.amueblado && !depto.mascotas && !depto.servicios) {
                            Text(
                                "No se especificaron servicios adicionales.",
                                color = Color.Gray,
                                fontSize = 14.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // --- SECCIÓN 4: Descripción ---
                    Text(
                        "Descripción de la propiedad",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = depto.descripcion,
                        color = Color(0xFF444444),
                        lineHeight = 24.sp,
                        fontSize = 15.sp
                    )

                    Spacer(modifier = Modifier.height(40.dp))

                    // --- SECCIÓN 5: Botón de Acción ---
                    Button(
                        onClick = { /* Lógica para contactar al userId: depto.userId */ },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                    ) {
                        Text(
                            "Contactar Anunciante",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

/**
 * Componente reutilizable para las tarjetas de características (Tags)
 */
@Composable
fun FeatureCard(icon: ImageVector, text: String) {
    Column(
        modifier = Modifier
            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(12.dp))
            .padding(16.dp)
            .width(90.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = Color.Black
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color.DarkGray
        )
    }
}