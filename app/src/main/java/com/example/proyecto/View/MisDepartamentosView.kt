package com.example.proyecto.View

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import com.example.proyecto.ViewModel.MisDepartamentosViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisDepartamentosView(navController: NavController, viewModel: MisDepartamentosViewModel) {
    val context = LocalContext.current
    val departamentos = viewModel.departamentos
    val isLoading = viewModel.isLoading
    var showDeleteDialog by remember { mutableStateOf<String?>(null) }
    var showEditSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadMisDepartamentos()
    }

    LaunchedEffect(viewModel.isDeleted) {
        if (viewModel.isDeleted) {
            Toast.makeText(context, "Departamento eliminado exitosamente", Toast.LENGTH_SHORT).show()
            viewModel.resetDeleteState()
        }
    }

    LaunchedEffect(viewModel.isUpdated) {
        if (viewModel.isUpdated) {
            Toast.makeText(context, "Departamento actualizado exitosamente", Toast.LENGTH_SHORT).show()
            viewModel.resetUpdateState()
            showEditSheet = false
            viewModel.departamentoToEdit = null
        }
    }

    LaunchedEffect(viewModel.errorMessage) {
        viewModel.errorMessage?.let { error ->
            Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Mis Departamentos",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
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
        },
        containerColor = Color(0xFFFAFAFA)
    ) { innerPadding ->
        if (showEditSheet && viewModel.departamentoToEdit != null) {
            ModalBottomSheet(
                onDismissRequest = {
                    showEditSheet = false
                    viewModel.departamentoToEdit = null
                },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = Color.White
            ) {
                EditDepartmentForm(
                    dep = viewModel.departamentoToEdit!!,
                    viewModel = viewModel,
                    onDismiss = {
                        showEditSheet = false
                        viewModel.departamentoToEdit = null
                    }
                )
            }
        }

        if (isLoading && departamentos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.Black)
            }
        } else if (departamentos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Home,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = Color.Gray
                    )
                    Text(
                        text = "No tienes departamentos publicados",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Gray
                    )
                    Text(
                        text = "Publica tu primer departamento desde el inicio",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Mis Publicaciones",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.Black
                    )
                    Text(
                        text = "${departamentos.size} departamento${if (departamentos.size != 1) "s" else ""} publicado${if (departamentos.size != 1) "s" else ""}",
                        fontSize = 15.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 20.dp)
                    )
                }
                items(departamentos) { dep ->
                    MiDepartamentoItem(
                        dep = dep,
                        onEditClick = {
                            viewModel.departamentoToEdit = dep
                            showEditSheet = true
                        },
                        onDeleteClick = {
                            showDeleteDialog = dep.id
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }

        // Diálogo de confirmación para eliminar
        showDeleteDialog?.let { depId ->
            AlertDialog(
                onDismissRequest = { showDeleteDialog = null },
                title = { Text("Eliminar Departamento", fontWeight = FontWeight.Bold) },
                text = { Text("¿Estás seguro de que deseas eliminar este departamento? Esta acción no se puede deshacer.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.deleteDepartamento(depId)
                            showDeleteDialog = null
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
                    ) {
                        Text("Eliminar", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = null }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
fun MiDepartamentoItem(
    dep: DepartamentoModel,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFEEEEEE), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column {
            // Imagen
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Color(0xFFF9F9F9))
            ) {
                if (!dep.imagenPath.isNullOrEmpty()) {
                    AsyncImage(
                        model = dep.imagenPath,
                        contentDescription = "Imagen de ${dep.direccion}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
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

            // Contenido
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
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "$${dep.precio}",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Tags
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

                // Botones de acción
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onEditClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Black)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Editar")
                    }

                    OutlinedButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Eliminar", color = Color.Red)
                    }
                }
            }
        }
    }
}

@Composable
fun EditDepartmentForm(
    dep: DepartamentoModel,
    viewModel: MisDepartamentosViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    var direccion by remember { mutableStateOf(dep.direccion) }
    var precio by remember { mutableStateOf(dep.precio) }
    var descripcion by remember { mutableStateOf(dep.descripcion) }
    var mascotas by remember { mutableStateOf(dep.mascotas) }
    var servicios by remember { mutableStateOf(dep.servicios) }
    var amueblado by remember { mutableStateOf(dep.amueblado) }
    var imagenPath by remember { mutableStateOf<String?>(dep.imagenPath) }

    val maxLength = 200

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val path = viewModel.saveImageToInternalStorage(context, it)
            if (path != null) imagenPath = path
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
        Text(
            "Editar Departamento",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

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
                    .height(120.dp),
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
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                if (imagenPath != null) Color(0xFF4CAF50) else Color(0xFFE0E0E0)
            )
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
                    viewModel.updateDepartamento(
                        depId = dep.id,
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
            Text("Guardar Cambios", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}
