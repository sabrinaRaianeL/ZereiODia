package com.example.zereiodia.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zereiodia.data.TaskRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Classe de estado da tela de estatísticas
data class StatisticsUiState(
    val totalTasks: Int = 0,
    val completedTasks: Int = 0,
    val pendingTasks: Int = 0,
    val completionPercentage: Float = 0f,
    val currentDate: String = "",
    val currentStreak: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
class StatisticsViewModel (private val repository: TaskRepository) : ViewModel() {

    // Obtém a data atual
    private fun getTodayDate(): String = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

    // Flow das estatísticas
    val uiState: StateFlow<StatisticsUiState> = repository.getDistinctCompletionDates().flatMapLatest { completionDates ->
        val today = getTodayDate()
        combine(
            repository.getTotalTasksCount(today),
            repository.getCompletedTasksCount(today),
            repository.getPendingTasksCount(today)
        ) { total, completed, pending ->
            val percentage = if (total > 0) {
                completed.toFloat() / total.toFloat() * 100
            } else {
                0f
            }

            val streak = calculateStreak(completionDates)

            // Atualiza o estado da tela com as estatísticas
            StatisticsUiState(
                totalTasks = total,
                completedTasks = completed,
                pendingTasks = pending,
                completionPercentage = percentage,
                currentDate = today,
                currentStreak = streak
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StatisticsUiState(currentDate = getTodayDate())
    )

    private fun calculateStreak(dates: List<String>): Int {
        if (dates.isEmpty()) return 0

        // Formata a data
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val calendar = Calendar.getInstance()
        val dateSet = dates.toSet()

        val todayStr = sdf.format(calendar.time)

        // Verifica se alguma tarefa foi concluída na data atual ou no dia anterior
        var checkDateStr = if (dateSet.contains(todayStr)) {
            todayStr
        } else {
            calendar.add(Calendar.DAY_OF_YEAR, -1)
            val yesterdayStr = sdf.format(calendar.time)
            if (dateSet.contains(yesterdayStr)) {
                yesterdayStr
            } else {
                return 0
            }
        }

        // Calcula o Streak
        var currentStreak = 0
        while (dateSet.contains(checkDateStr)) {
            currentStreak++
            val parsedDate = sdf.parse(checkDateStr) ?: break
            calendar.time = parsedDate
            calendar.add(Calendar.DAY_OF_YEAR, -1)
            checkDateStr = sdf.format(calendar.time)
        }

        return currentStreak
    }

}