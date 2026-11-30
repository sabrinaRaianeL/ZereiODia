package com.example.zereiodia.network

import com.google.gson.annotations.SerializedName

data class TaskDto(
    @SerializedName("id")
    val id: String? = null,
    @SerializedName("title")
    val title: String,
    @SerializedName("isDone")
    val isDone: Boolean = false,
    @SerializedName("dueDate")
    val dueDate: String? = null,
    @SerializedName("completedDate")
    val completedDate: String? = null
)
