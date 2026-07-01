package com.utp.taskapp.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.utp.taskapp.data.local.entity.Task
import com.utp.taskapp.ui.components.EstadoVacio
import com.utp.taskapp.ui.components.TaskDialog
import com.utp.taskapp.ui.components.TaskItem
import com.utp.taskapp.viewmodel.TaskViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(viewModel: TaskViewModel = viewModel()) {

    val tareas by viewModel.tareas.collectAsStateWithLifecycle()
    val mostrarDialogo by viewModel.mostrarDialogo.collectAsStateWithLifecycle()
    val tareaSeleccionada by viewModel.tareaSeleccionada.collectAsStateWithLifecycle()

    // Para controlar el diálogo de confirmación de eliminación
    var tareaParaEliminar by remember { mutableStateOf<Task?>(null) }

    // Comportamiento de scroll para la TopAppBar (se contrae al bajar)
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    // Contadores para el subtítulo
    val totalTareas = tareas.size
    val tareasCompletadas = tareas.count { it.completed }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Column {
                        Text("Mis Tareas")
                        if (totalTareas > 0) {
                            Text(
                                text = "$tareasCompletadas de $totalTareas completadas",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.abrirDialogoNuevaTarea() },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Nueva tarea") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (tareas.isEmpty()) {
                EstadoVacio()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = 8.dp,
                        bottom = 88.dp // espacio para el FAB
                    )
                ) {
                    // Separar pendientes y completadas visualmente
                    val pendientes = tareas.filter { !it.completed }
                    val completadas = tareas.filter { it.completed }

                    if (pendientes.isNotEmpty()) {
                        item {
                            EtiquetaSeccion(texto = "Pendientes (${pendientes.size})")
                        }
                        items(
                            items = pendientes,
                            key = { it.id }
                        ) { tarea ->
                            AnimatedVisibility(
                                visible = true,
                                enter = slideInVertically() + fadeIn(),
                                exit = slideOutVertically() + fadeOut()
                            ) {
                                TaskItem(
                                    task = tarea,
                                    onToggleCompletado = { viewModel.toggleCompletado(tarea) },
                                    onEditar = { viewModel.abrirDialogoEditar(tarea) },
                                    onEliminar = { tareaParaEliminar = tarea }
                                )
                            }
                        }
                    }

                    if (completadas.isNotEmpty()) {
                        item {
                            EtiquetaSeccion(
                                texto = "Completadas (${completadas.size})",
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                        items(
                            items = completadas,
                            key = { it.id }
                        ) { tarea ->
                            TaskItem(
                                task = tarea,
                                onToggleCompletado = { viewModel.toggleCompletado(tarea) },
                                onEditar = { viewModel.abrirDialogoEditar(tarea) },
                                onEliminar = { tareaParaEliminar = tarea }
                            )
                        }
                    }
                }
            }
        }

        // Diálogo de agregar / editar
        if (mostrarDialogo) {
            TaskDialog(
                tareaEditar = tareaSeleccionada,
                onConfirmar = { titulo, descripcion ->
                    viewModel.guardarTarea(titulo, descripcion)
                },
                onDismiss = { viewModel.cerrarDialogo() }
            )
        }

        // Diálogo de confirmación de eliminación
        tareaParaEliminar?.let { tarea ->
            AlertDialog(
                onDismissRequest = { tareaParaEliminar = null },
                title = { Text("Eliminar tarea") },
                text = { Text("¿Deseas eliminar \"${tarea.title}\"? Esta acción no se puede deshacer.") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.eliminarTarea(tarea)
                            tareaParaEliminar = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Eliminar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { tareaParaEliminar = null }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
private fun EtiquetaSeccion(texto: String, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(horizontal = 20.dp, vertical = 6.dp)
    )
}
