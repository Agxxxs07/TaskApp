package com.utp.taskapp.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.utp.taskapp.data.local.dao.TaskDao
import com.utp.taskapp.data.local.entity.Task

@Database(
    entities = [Task::class],
    version = 1,
    exportSchema = false
)
abstract class TaskDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao

    companion object {
        // Volatile garantiza visibilidad entre hilos
        @Volatile
        private var instancia: TaskDatabase? = null

        fun getInstance(context: Context): TaskDatabase {
            return instancia ?: synchronized(this) {
                val nuevaInstancia = Room.databaseBuilder(
                    context.applicationContext,
                    TaskDatabase::class.java,
                    "task_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                instancia = nuevaInstancia
                nuevaInstancia
            }
        }
    }
}
