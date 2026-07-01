package com.utp.taskapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.utp.taskapp.data.local.entity.Task

@Composable
fun TaskDialog(
    tareaEditar: Task?,          // null = nueva tarea, Task = editar existente
    onConfirmar: (titulo: String, descripcion: String) -> Unit,
    onDismiss: () -> Unit
) {
    val esEdicion = tareaEditar != null

    var titulo by remember(tareaEditar) {
        mutableStateOf(tareaEditar?.title ?: "")
    }
    var descripcion by remember(tareaEditar) {
        mutableStateOf(tareaEditar?.description ?: "")
    }

    val tituloValido = titulo.isNotBlank()
    val focoTitulo = remember { FocusRequester() }
    val teclado = LocalSoftwareKeyboardController.current

    // Pone el foco en el campo título al abrir el diálogo
    LaunchedEffect(Unit) {
        focoTitulo.requestFocus()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (esEdicion) "Editar tarea" else "Nueva tarea",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título *") },
                    singleLine = true,
                    isError = titulo.isEmpty() && esEdicion,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focoTitulo),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    supportingText = {
                        if (!tituloValido && titulo.isEmpty()) {
                            // solo muestra error si el usuario borró el campo en edición
                        }
                    }
                )

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción (opcional)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (tituloValido) {
                                teclado?.hide()
                                onConfirmar(titulo, descripcion)
                            }
                        }
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmar(titulo, descripcion) },
                enabled = tituloValido
            ) {
                Text(if (esEdicion) "Guardar" else "Agregar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
