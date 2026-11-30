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

    // HTTP GET: Sincroniza tarefas do servidor com o banco local sem duplicar
    suspend fun syncTasksFromRemote() {
        runCatching {
            val remoteTasks = apiService.getTasks()
            remoteTasks.forEach { dto ->
                val existing = dto.id?.let { taskDao.getTaskByRemoteId(it) }
                if (existing == null) {
                    taskDao.insertTask(dto.toTask())
                } else {
                    taskDao.updateTask(dto.toTask().copy(id = existing.id))
                }
            }
        }
    }

    // HTTP POST: Insere a tarefa no banco local, captura o ID gerado e vincula ao remoteId da API
    suspend fun insert(task: Task) {
        val localId = taskDao.insertTask(task)
        runCatching {
            val createdDto = apiService.createTask(task.toTaskDto())
            if (createdDto.id != null) {
                taskDao.updateTask(task.copy(id = localId, remoteId = createdDto.id))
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
        dueDate = dueDate?.takeIf { it.contains("/") },
        completedDate = completedDate?.takeIf { it.contains("/") }
    )

    private fun Task.toTaskDto(): TaskDto = TaskDto(
        id = remoteId,
        title = title,
        isDone = isDone,
        dueDate = dueDate,
        completedDate = completedDate
    )
}