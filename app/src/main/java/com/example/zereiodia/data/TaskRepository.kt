package com.example.zereiodia.data

import com.example.zereiodia.model.Task
import com.example.zereiodia.network.RetrofitClient
import com.example.zereiodia.network.TaskApiService
import com.example.zereiodia.network.TaskDto
import kotlinx.coroutines.flow.Flow

class TaskRepository(
    private val taskDao: TaskDao,
    private val apiService: TaskApiService = RetrofitClient.apiService
) {

    // Fluxos para ordenar as tarefas
    val allTasks: Flow<List<Task>> = taskDao.getAllTasks()
    val allTasksByTitle: Flow<List<Task>> = taskDao.getAllTasksByTitle()
    val allTasksByDueDate: Flow<List<Task>> = taskDao.getAllTasksByDueDate()

    // Funções para a tela do dashboard
    fun getTotalTasksCount(date: String): Flow<Int> {
        return taskDao.getTotalTasksCount(date)
    }

    fun getCompletedTasksCount(date: String): Flow<Int> {
        return taskDao.getCompletedTasksCount(date)
    }

    fun getPendingTasksCount(date: String): Flow<Int> {
        return taskDao.getPendingTasksCount(date)
    }

    // Função para o streak
    fun getDistinctCompletionDates(): Flow<List<String>> {
        return taskDao.getDistinctCompletionDates()
    }

    // HTTP GET: Sincroniza tarefas do servidor com o banco local
    suspend fun syncTasksFromRemote() {
        runCatching {
            val remoteTasks = apiService.getTasks()
            remoteTasks.forEach { dto ->
                taskDao.insertTask(dto.toTask())
            }
        }
    }

    // HTTP POST: Insere a tarefa no banco local e envia para a API REST
    suspend fun insert(task: Task) {
        taskDao.insertTask(task)
        runCatching {
            val createdDto = apiService.createTask(task.toTaskDto())
            if (createdDto.id != null) {
                taskDao.updateTask(task.copy(remoteId = createdDto.id))
            }
        }
    }

    // HTTP PUT: Atualiza a tarefa no banco local e no servidor via API REST
    suspend fun update(task: Task) {
        taskDao.updateTask(task)
        task.remoteId?.let { remoteId ->
            runCatching {
                apiService.updateTask(remoteId, task.toTaskDto())
            }
        }
    }

    // HTTP DELETE: Deleta a tarefa do banco local e do servidor via API REST
    suspend fun delete(task: Task) {
        taskDao.deleteTask(task)
        task.remoteId?.let { remoteId ->
            runCatching {
                apiService.deleteTask(remoteId)
            }
        }
    }

    private fun TaskDto.toTask(): Task = Task(
        remoteId = id,
        title = title,
        isDone = isDone,
        dueDate = dueDate,
        completedDate = completedDate
    )

    private fun Task.toTaskDto(): TaskDto = TaskDto(
        id = remoteId,
        title = title,
        isDone = isDone,
        dueDate = dueDate,
        completedDate = completedDate
    )
}
