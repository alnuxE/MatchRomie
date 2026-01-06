package com.example.proyecto.View

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.proyecto.Model.DepartamentoModel
import com.example.proyecto.ViewModel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeView(navController: NavController, viewModel: HomeViewModel) {
    var showSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val departamentos = viewModel.departamentos
    val isLoading = viewModel.isLoading

    LaunchedEffect(Unit) {
        viewModel.loadDepartamentos()
    }


    Scaffold(
        topBar = { TopBarNextStyle(navController, viewModel) },
        bottomBar = { BottomMenuNextStyle(navController) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showSheet = true },
                containerColor = Color.Black,
                contentColor = Color.White,
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .size(64.dp)
                    .offset(y = 50.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Publicar",
                    modifier = Modifier.size(32.dp)
                )
            }
        },
        floatingActionButtonPosition = FabPosition.Center,
        containerColor = Color(0xFFFAFAFA)
    ) { innerPadding ->

        if (showSheet) {
            ModalBottomSheet(
                onDismissRequest = { showSheet = false },
                sheetState = sheetState,
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                AddDepartmentForm(onDismiss = { showSheet = false }, viewModel)
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Departamentos cerca de ti",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-1).sp,
                    color = Color.Black
                )
                Text(
                    text = "Encuentra tu próximo hogar hoy",
                    fontSize = 15.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 20.dp)
                )
            }
            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color.Black)
                    }
                }
            }
            items(departamentos) { dep ->
                DepartmentItem(dep) {
                    navController.navigate("detalles/${dep.id}")
                }
            }

        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBarNextStyle(navController: NavController, viewModel: HomeViewModel) {
    // Estado para controlar el menú desplegable del perfil
    var showMenu by remember { mutableStateOf(false) }

    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color.Black, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("M", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text("Match Romie", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        actions = {
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .border(1.dp, Color(0xFFE5E5E5), CircleShape)
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF0F0F0))
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = Color.Black,
                            modifier = Modifier.align(Alignment.Center).size(20.dp)
                        )
                    }
                }

                // MENÚ DESPLEGABLE DE PERFIL
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    modifier = Modifier
                        .width(200.dp)
                        .background(Color.White)
                        .padding(vertical = 8.dp)
                ) {
                    // ENCABEZADO: Email del usuario
                    Text(
                        text = viewModel.getCurrentUserEmail(),
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.Black
                    )

                    HorizontalDivider(modifier = Modifier.padding(horizontal = 8.dp), color = Color(0xFFF0F0F0))

                    // BOTÓN PERFIL
                    DropdownMenuItem(
                        text = { Text("Mi Perfil", fontWeight = FontWeight.Medium) },
                        leadingIcon = { Icon(Icons.Outlined.AccountCircle, contentDescription = null, modifier = Modifier.size(20.dp)) },
                        onClick = {
                            showMenu = false
                            navController.navigate("Perfil")
                        }
                    )

                    // BOTÓN MIS DEPARTAMENTOS
                    DropdownMenuItem(
                        text = { Text("Mis Departamentos", fontWeight = FontWeight.Medium) },
                        leadingIcon = { Icon(Icons.Outlined.Home, contentDescription = null, modifier = Modifier.size(20.dp)) },
                        onClick = {
                            showMenu = false
                            navController.navigate("MisDepartamentos")
                        }
                    )

                    // BOTÓN CERRAR SESIÓN
                    DropdownMenuItem(
                        text = { Text("Cerrar Sesión", color = Color.Red, fontWeight = FontWeight.Medium) },
                        leadingIcon = { Icon(Icons.Outlined.ExitToApp, contentDescription = null, tint = Color.Red, modifier = Modifier.size(20.dp)) },
                        onClick = {
                            showMenu = false
                            viewModel.signOut(navController)
                        }
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
        modifier = Modifier.border(0.5.dp, Color(0xFFEEEEEE))
    )
}

@Composable
fun AddDepartmentForm(onDismiss: () -> Unit, viewModel: HomeViewModel) {
    val context = LocalContext.current

    var direccion by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") } // <-- Nuevo estado
    var mascotas by remember { mutableStateOf(false) }
    var servicios by remember { mutableStateOf(false) }
    var amueblado by remember { mutableStateOf(false) }
    var imagenPath by remember { mutableStateOf<String?>(null) }

    val maxLength = 200 // Límite de caracteres

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val path = viewModel.saveImageToInternalStorage(context, it)
            if (path != null) imagenPath = path
        }
    }

    LaunchedEffect(viewModel.isSaved) {
        if (viewModel.isSaved) {
            Toast.makeText(context, "Se creó con éxito", Toast.LENGTH_SHORT).show()
            onDismiss()
            viewModel.resetSaveState()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 40.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("Nuevo Departamento", fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))

        OutlinedTextField(
            value = direccion,
            onValueChange = { direccion = it },
            label = { Text("Dirección exacta") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedTextField(
            value = precio,
            onValueChange = { precio = it },
            label = { Text("Precio mensual") },
            prefix = { Text("$ ") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        // --- NUEVO CAMPO: DESCRIPCIÓN ---
        Column {
            OutlinedTextField(
                value = descripcion,
                onValueChange = {
                    if (it.length <= maxLength) descripcion = it
                },
                label = { Text("Descripción") },
                placeholder = { Text("Cuéntanos más sobre el lugar...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp), // Más alto para que parezca área de texto
                shape = RoundedCornerShape(12.dp),
                maxLines = 5,
                supportingText = {
                    Text(
                        text = "${descripcion.length} / $maxLength",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End,
                        fontSize = 12.sp,
                        color = if (descripcion.length >= maxLength) Color.Red else Color.Gray
                    )
                }
            )
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color(0xFFEEEEEE))

        FeatureToggle(Icons.Default.Pets, "¿Permiten mascotas?", mascotas) { mascotas = it }
        FeatureToggle(Icons.Default.FlashOn, "¿Incluye todos los servicios?", servicios) { servicios = it }
        FeatureToggle(Icons.Default.Chair, "¿Está amueblado?", amueblado) { amueblado = it }

        Text("Fotos del lugar", fontWeight = FontWeight.Bold, fontSize = 16.sp)

        Button(
            onClick = { launcher.launch("image/*") },
            modifier = Modifier.fillMaxWidth().height(80.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (imagenPath != null) Color(0xFFE8F5E9) else Color(0xFFF5F5F5)
            ),
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, if (imagenPath != null) Color(0xFF4CAF50) else Color(0xFFE0E0E0))
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = if (imagenPath != null) Icons.Default.CheckCircle else Icons.Default.AddPhotoAlternate,
                    contentDescription = null,
                    tint = if (imagenPath != null) Color(0xFF4CAF50) else Color.Gray
                )
                Text(
                    text = if (imagenPath != null) "¡Imagen lista!" else "Seleccionar fotos",
                    color = if (imagenPath != null) Color(0xFF4CAF50) else Color.Gray,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                if (direccion.isNotBlank() && precio.isNotBlank() && descripcion.isNotBlank()) {
                    viewModel.newDep(
                        direccion = direccion,
                        precio = precio,
                        descripcion = descripcion,
                        mascotas = mascotas,
                        servicios = servicios,
                        amueblado = amueblado,
                        imagenPath = imagenPath
                    )
                } else {
                    Toast.makeText(context, "Por favor completa los campos obligatorios", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
        ) {
            Text("Publicar Propiedad", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun FeatureToggle(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color.Gray)
            Spacer(modifier = Modifier.width(12.dp))
            Text(label, fontSize = 15.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color.Black)
        )
    }
}

@Composable
fun DepartmentItem(dep: DepartamentoModel, onDetailClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .border(1.dp, Color(0xFFEEEEEE), RoundedCornerShape(16.dp))
        ) {

            // ───────── Imagen (Carga desde Path) ─────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Color(0xFFF9F9F9))
            ) {
                if (!dep.imagenPath.isNullOrEmpty()) {
                    // Usamos AsyncImage de Coil
                    AsyncImage(
                        model = dep.imagenPath, // El path: "/data/user/0/.../img_123.jpg"
                        contentDescription = "Imagen de ${dep.direccion}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop, // Para que llene el espacio sin deformarse
                        error = rememberVectorPainter(Icons.Outlined.Image), // Si falla carga el icono
                        placeholder = rememberVectorPainter(Icons.Outlined.Image) // Mientras carga
                    )
                } else {
                    // Si el path es nulo, mostramos el Icono que tenías originalmente
                    Icon(
                        Icons.Outlined.Image,
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(40.dp),
                        tint = Color(0xFFE0E0E0)
                    )
                }
            }

            // ───────── Contenido ─────────
            Column(modifier = Modifier.padding(16.dp)) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = dep.direccion,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        maxLines = 1,
                        modifier = Modifier.weight(1f) // Evita que el texto empuje el precio fuera
                    )

                    Text(
                        text = "$${dep.precio}", // Agregué el signo de peso
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Tags / características
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (dep.mascotas) {
                        FeatureTag(icon = Icons.Default.Pets, text = "Mascotas")
                    }
                    if (dep.servicios) {
                        FeatureTag(icon = Icons.Default.FlashOn, text = "Servicios")
                    }
                    if (dep.amueblado) {
                        FeatureTag(icon = Icons.Default.Chair, text = "Amueblado")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { onDetailClick() },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Detalles", color = Color.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun FeatureTag(icon: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = Color.Black,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}


@Composable
fun BottomMenuNextStyle(navController: NavController) {
    BottomAppBar(
        containerColor = Color.White,
        modifier = Modifier.height(85.dp).border(0.5.dp, Color(0xFFE5E5E5)),
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.navigate("MisDepartamentos") }) { 
                Icon(Icons.Outlined.List, "Mis Departamentos", tint = Color.Black) 
            }
            IconButton(onClick = { }) { Icon(Icons.Outlined.ChatBubbleOutline, "Mensajes") }
            Spacer(modifier = Modifier.width(64.dp))
            IconButton(onClick = { }) { Icon(Icons.Outlined.Notifications, "Notificaciones") }
            IconButton(onClick = { }) { Icon(Icons.Outlined.Settings, "Ajustes") }
        }
    }
}
