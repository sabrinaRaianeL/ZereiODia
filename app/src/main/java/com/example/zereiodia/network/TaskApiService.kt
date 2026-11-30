package com.example.zereiodia.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface TaskApiService {

    // HTTP GET: Buscar todas as tarefas salvas remotamente
    @GET("tasks")
    suspend fun getTasks(): List<TaskDto>

    // HTTP POST: Enviar nova tarefa para o servidor
    @POST("tasks")
    suspend fun createTask(@Body task: TaskDto): TaskDto

    // HTTP PUT: Atualizar dados de uma tarefa existente no servidor
    @PUT("tasks/{id}")
    suspend fun updateTask(
        @Path("id") id: String,
        @Body task: TaskDto
    ): TaskDto

    // HTTP DELETE: Deletar tarefa do servidor
    @DELETE("tasks/{id}")
    suspend fun deleteTask(
        @Path("id") id: String
    ): Response<Unit>
}
