package com.example.taskmanager.data

import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {
    fun getAllTasks(): Flow<List<TaskEntity>> = taskDao.getAllTasks()

    suspend fun insertTask(task: TaskEntity) {
        try {
            taskDao.insertTask(task)
        } catch (e: Exception) {
            throw Exception("Ошибка при сохранении задачи: ${e.message}")
        }
    }

    suspend fun updateTask(task: TaskEntity) {
        try {
            taskDao.updateTask(task)
        } catch (e: Exception) {
            throw Exception("Ошибка при обновлении задачи: ${e.message}")
        }
    }

    suspend fun deleteTask(task: TaskEntity) {
        try {
            taskDao.deleteTask(task)
        } catch (e: Exception) {
            throw Exception("Ошибка при удалении задачи: ${e.message}")
        }
    }

    suspend fun getTaskById(taskId: Int): TaskEntity? {
        return try {
            taskDao.getTaskById(taskId)
        } catch (e: Exception) {
            null
        }
    }
}