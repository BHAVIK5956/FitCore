package com.aurix.fitcore.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aurix.fitcore.data.model.DailyLog
import com.aurix.fitcore.data.repository.DailyLogRepository
import com.aurix.fitcore.data.repository.HealthSnapshotRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

enum class ProgressRange(val days: Int, val label: String) {
    WEEK(7, "7 Days"),
    MONTH(30, "30 Days"),
    QUARTER(90, "90 Days")
}

data class ProgressUiState(
    val isLoading: Boolean = true,
    val selectedRange: ProgressRange = ProgressRange.WEEK,
    val weightTrend: List<Pair<LocalDate, Float>> = emptyList(),
    val stepTrend: List<Pair<LocalDate, Int>> = emptyList(),
    val bmiTrend: List<Pair<LocalDate, Float>> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
class ProgressViewModel @Inject constructor(
    private val dailyLogRepository: DailyLogRepository,
    private val healthSnapshotRepository: HealthSnapshotRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProgressUiState())
    val uiState: StateFlow<ProgressUiState> = _uiState.asStateFlow()

    private val _selectedRange = MutableStateFlow(ProgressRange.WEEK)

    init {
        viewModelScope.launch {
            _selectedRange.collect { range ->
                loadProgressData(range)
            }
        }
    }

    fun setRange(range: ProgressRange) {
        _selectedRange.value = range
    }

    private suspend fun loadProgressData(range: ProgressRange) {
        _uiState.update { it.copy(isLoading = true, selectedRange = range) }

        try {
            val endDate = LocalDate.now()
            val startDate = endDate.minusDays(range.days.toLong())

            // Collect weight trend from DailyLog entries that have weight
            dailyLogRepository.getRecentLogs(range.days).collect { logs ->
                val weightData = logs
                    .filter { it.weightKg != null }
                    .map { it.date to it.weightKg!! }
                    .sortedBy { it.first }

                val stepData = logs
                    .map { it.date to it.steps }
                    .sortedBy { it.first }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        weightTrend = weightData,
                        stepTrend = stepData,
                        errorMessage = null
                    )
                }
            }

            // Collect BMI trend from HealthSnapshots
            healthSnapshotRepository.getAllOrdered().collect { snapshots ->
                val bmiData = snapshots
                    .filter { it.date >= startDate }
                    .map { it.date to it.bmi }
                    .sortedBy { it.first }

                _uiState.update {
                    it.copy(bmiTrend = bmiData)
                }
            }
        } catch (e: Exception) {
            _uiState.update {
                it.copy(isLoading = false, errorMessage = e.message)
            }
        }
    }
}
