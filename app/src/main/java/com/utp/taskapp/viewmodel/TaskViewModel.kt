package com.utp.taskapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.utp.taskapp.data.local.database.TaskDatabase
import com.utp.taskapp.data.local.entity.Task
import com.utp.taskapp.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskViewModel(app: Application) : AndroidViewModel(app) {

    private val repositorio: TaskRepository

    // Lista de tareas expuesta como StateFlow (inmutable hacia la UI)
    val tareas: StateFlow<List<Task>>

    // Estado para controlar el diálogo de agregar/editar
    private val _tareaSeleccionada = MutableStateFlow<Task?>(null)
    val tareaSeleccionada: StateFlow<Task?> = _tareaSeleccionada

    private val _mostrarDialogo = MutableStateFlow(false)
    val mostrarDialogo: StateFlow<Boolean> = _mostrarDialogo

    init {
        val dao = TaskDatabase.getInstance(app).taskDao()
        repositorio = TaskRepository(dao)

        tareas = repositorio.todasLasTareas
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    fun abrirDialogoNuevaTarea() {
        _tareaSeleccionada.value = null
        _mostrarDialogo.value = true
    }

    fun abrirDialogoEditar(task: Task) {
        _tareaSeleccionada.value = task
        _mostrarDialogo.value = true
    }

    fun cerrarDialogo() {
        _mostrarDialogo.value = false
        _tareaSeleccionada.value = null
    }

    fun guardarTarea(titulo: String, descripcion: String) {
        if (titulo.isBlank()) return

        viewModelScope.launch {
            val tareaExistente = _tareaSeleccionada.value
            if (tareaExistente != null) {
                // Editar tarea existente
                repositorio.actualizarTarea(
                    tareaExistente.copy(title = titulo.trim(), description = descripcion.trim())
                )
            } else {
                // Crear tarea nueva
                repositorio.insertarTarea(
                    Task(title = titulo.trim(), description = descripcion.trim())
                )
            }
            cerrarDialogo()
        }
    }

    fun eliminarTarea(task: Task) {
        viewModelScope.launch {
            repositorio.eliminarTarea(task)
        }
    }

    fun toggleCompletado(task: Task) {
        viewModelScope.launch {
            repositorio.actualizarCompletado(task.id, !task.completed)
        }
    }
}
