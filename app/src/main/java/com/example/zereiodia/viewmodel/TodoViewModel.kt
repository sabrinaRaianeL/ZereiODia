package com.example.zereiodia.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zereiodia.data.TaskRepository
import com.example.zereiodia.data.UserPreferencesRepository
import com.example.zereiodia.model.Task
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class TodoViewModel (private val repository: TaskRepository, private val preferencesRepository: UserPreferencesRepository) : ViewModel() {

    val sortOrder = preferencesRepository.sortOrderFlow

    // Flow das tarefas ordenadas
    val tasks: StateFlow<List<Task>> = sortOrder.flatMapLatest {
        order -> when (order) {
            "TITLE" -> repository.allTasksByTitle
            "DUE_DATE" -> repository.allTasksByDueDate
            else -> repository.allTasks
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Inicializa a sincronização com a API
    init {
        syncFromRemote()
    }

    // Sincroniza as tarefas com a API
    fun syncFromRemote() {
        viewModelScope.launch {
            repository.syncTasksFromRemote()
        }
    }

    // Atualiza a ordem das tarefas
    fun updateSortOrder(newOrder: String) {
        viewModelScope.launch {
            preferencesRepository.saveSortOrder(newOrder)
        }
    }

    fun addTask(title: String, dueDate: String? = null) {
        if (title.isBlank()) return

        viewModelScope.launch {
            val newTask = Task(
                title = title.trim(),
                dueDate = dueDate
            )
            repository.insert(newTask)
        }
    }

    // Atualiza a tarefa
    fun toggleTask(task: Task) {
        viewModelScope.launch {
            val todayFormatted = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

            val updatedTask = task.copy(
                isDone = !task.isDone,
                completedDate = if (!task.isDone) todayFormatted else null
            )
            repository.update(updatedTask)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.delete(task)
        }
    }
}