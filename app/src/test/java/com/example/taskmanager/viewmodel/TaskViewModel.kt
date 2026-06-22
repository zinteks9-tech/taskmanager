package com.example.taskmanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanager.data.TaskEntity
import com.example.taskmanager.data.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class UiState {
    object Loading : UiState()
    data class Success(val tasks: List<TaskEntity>) : UiState()
    data class Error(val message: String) : UiState()
}

class TaskViewModel(private val repository: TaskRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _selectedTask = MutableStateFlow<TaskEntity?>(null)
    val selectedTask: StateFlow<TaskEntity?> = _selectedTask.asStateFlow()

    private val _operationStatus = MutableStateFlow<String?>(null)
    val operationStatus: StateFlow<String?> = _operationStatus.asStateFlow()

    init {
        loadTasks()
    }

    fun loadTasks() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                repository.getAllTasks().collect { tasks ->
                    _uiState.value = UiState.Success(tasks)
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Ошибка загрузки задач: ${e.message}")
            }
        }
    }

    fun addTask(title: String, description: String) {
        if (title.isBlank()) {
            _operationStatus.value = "Название задачи не может быть пустым"
            return
        }

        viewModelScope.launch {
            try {
                val task = TaskEntity(
                    title = title,
                    description = description
                )
                repository.insertTask(task)
                _operationStatus.value = "Задача успешно добавлена"
                clearOperationStatus()
            } catch (e: Exception) {
                _operationStatus.value = "Ошибка: ${e.message}"
                clearOperationStatus()
            }
        }
    }

    fun updateTask(task: TaskEntity) {
        viewModelScope.launch {
            try {
                repository.updateTask(task)
                _operationStatus.value = "Задача обновлена"
                clearOperationStatus()
            } catch (e: Exception) {
                _operationStatus.value = "Ошибка: ${e.message}"
                clearOperationStatus()
            }
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            try {
                repository.deleteTask(task)
                _operationStatus.value = "Задача удалена"
                clearOperationStatus()
            } catch (e: Exception) {
                _operationStatus.value = "Ошибка: ${e.message}"
                clearOperationStatus()
            }
        }
    }

    fun selectTask(task: TaskEntity?) {
        _selectedTask.value = task
    }

    fun toggleTaskCompletion(task: TaskEntity) {
        val updatedTask = task.copy(isCompleted = !task.isCompleted)
        updateTask(updatedTask)
    }

    private fun clearOperationStatus() {
        viewModelScope.launch {
            kotlinx.coroutines.delay(3000)
            _operationStatus.value = null
        }
    }
}