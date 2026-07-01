package com.utp.taskapp.data.repository

import com.utp.taskapp.data.local.dao.TaskDao
import com.utp.taskapp.data.local.entity.Task
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {

    // Flow que emite la lista actualizada automáticamente cuando cambia la BD
    val todasLasTareas: Flow<List<Task>> = taskDao.getAllTasks()

    suspend fun obtenerTareaPorId(id: Int): Task? {
        return taskDao.getTaskById(id)
    }

    suspend fun insertarTarea(task: Task) {
        taskDao.insertTask(task)
    }

    suspend fun actualizarTarea(task: Task) {
        taskDao.updateTask(task)
    }

    suspend fun eliminarTarea(task: Task) {
        taskDao.deleteTask(task)
    }

    suspend fun actualizarCompletado(taskId: Int, completado: Boolean) {
        taskDao.updateTaskCompletion(taskId, completado)
    }
}
