package com.example.zereiodia.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.zereiodia.model.Task
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    // Queries para ordenação da lista de tarefas
    @Query("SELECT * FROM tasks ORDER BY id DESC")
    fun getAllTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks ORDER BY title ASC")
    fun getAllTasksByTitle(): Flow<List<Task>>

    @Query(""" SELECT * FROM tasks ORDER BY CASE WHEN dueDate IS NULL THEN 1 ELSE 0 END ASC,
        substr(dueDate, 7, 4) ASC,
        substr(dueDate, 4, 2) ASC,
        substr(dueDate, 1, 2) ASC """)
    fun getAllTasksByDueDate(): Flow<List<Task>>

    // Busca no banco local pelo ID da nuvem: usada na sincronização com a API (GET) para evitar duplicadas
    @Query("SELECT * FROM tasks WHERE remoteId = :remoteId LIMIT 1")
    suspend fun getTaskByRemoteId(remoteId: String): Task?

    // Operações de CRUD no banco local Room (usadas pelo app e pela sincronização com a API)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task): Long

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    // Queries para a tela do dashboard (refletem a data atual e tarefas ativas)
    @Query("SELECT COUNT(*) FROM tasks WHERE (isDone = 1 AND (completedDate = :date OR dueDate = :date)) OR (isDone = 0 AND (dueDate = :date OR dueDate IS NULL))")
    fun getTotalTasksCount(date: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM tasks WHERE isDone = 1 AND (completedDate = :date OR dueDate = :date)")
    fun getCompletedTasksCount(date: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM tasks WHERE isDone = 0 AND (dueDate = :date OR dueDate IS NULL)")
    fun getPendingTasksCount(date: String): Flow<Int>

    // Query para o streak
    @Query("SELECT DISTINCT completedDate FROM tasks WHERE isDone = 1 AND completedDate IS NOT NULL ORDER BY completedDate DESC")
    fun getDistinctCompletionDates(): Flow<List<String>>
}