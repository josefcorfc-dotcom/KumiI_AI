package com.example.kumiengine.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kumiengine.BuildConfig
import com.example.kumiengine.data.GithubRepoStats
import com.example.kumiengine.data.GithubRepository
import com.example.kumiengine.ml.ActivationType
import com.example.kumiengine.ml.SingleNeuronTrainer
import com.example.kumiengine.ml.TrainingSnapshot
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

enum class AppTab {
    DASHBOARD,
    TRAINING
}

data class LogEntry(
    val timestamp: String,
    val message: String
)

data class DashboardUiState(
    val selectedTab: AppTab = AppTab.DASHBOARD,
    val appVersion: String = BuildConfig.VERSION_NAME,
    val packageId: String = BuildConfig.APPLICATION_ID,
    val repoOwner: String = "aleph-sigma",
    val repoName: String = "Kumi-engine",
    val repoUrl: String = "https://github.com/aleph-sigma/Kumi-engine",
    val orcidUrl: String = "https://orcid.org/0009-0007-6963-1205",
    val githubStats: GithubRepoStats = GithubRepoStats(),
    val signalPoints: List<Float> = List(20) { 97.05f },
    val keypadDigits: List<Int> = (0..9).toList(),
    val training: TrainingSnapshot = SingleNeuronTrainer.createInitialState(),
    val logs: List<LogEntry> = emptyList()
)

class DashboardViewModel(
    private val repository: GithubRepository = GithubRepository()
) : ViewModel() {

    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    private var trainingJob: Job? = null

    private val _uiState = MutableStateFlow(
        DashboardUiState(
            repoOwner = repository.repoOwner,
            repoName = repository.repoName,
            repoUrl = repository.repoUrl,
            logs = listOf(
                entry("[SYS] Paquete ${BuildConfig.APPLICATION_ID} | Versión ${BuildConfig.VERSION_NAME}"),
                entry("[SYS] Consultando datos públicos de ${repository.repoOwner}/${repository.repoName}...")
            )
        )
    )
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        refreshGithubStats()
        startLocalSampleSignal()
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun refreshGithubStats() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(githubStats = it.githubStats.copy(isLoading = true, error = null))
            }
            val result = repository.fetchStats()
            result.fold(
                onSuccess = { stats ->
                    _uiState.update { state ->
                        state.copy(
                            githubStats = stats,
                            logs = (listOf(
                                entry("[GH] Estrellas: ${stats.stars ?: 0} | Forks: ${stats.forks ?: 0}")
                            ) + state.logs).take(30)
                        )
                    }
                },
                onFailure = { error ->
                    val message = error.message ?: "Error de red"
                    _uiState.update { state ->
                        state.copy(
                            githubStats = state.githubStats.copy(isLoading = false, error = message),
                            logs = (listOf(
                                entry("[WARN] Error al consultar GitHub: $message")
                            ) + state.logs).take(30)
                        )
                    }
                }
            )
        }
    }

    fun shuffleKeypad() {
        _uiState.update { state ->
            state.copy(
                keypadDigits = state.keypadDigits.shuffled(),
                logs = (listOf(entry("[UI] Teclado reorganizado localmente.")) + state.logs).take(30)
            )
        }
    }

    fun onDigitSelected(digit: Int, index: Int) {
        _uiState.update { state ->
            state.copy(
                logs = (listOf(
                    entry("[INPUT] Dígito $digit presionado en posición $index.")
                ) + state.logs).take(30)
            )
        }
    }

    fun selectActivation(activation: ActivationType) {
        stopTrainingLoop()
        _uiState.update { state ->
            val fresh = SingleNeuronTrainer.createInitialState(activation = activation)
            state.copy(
                training = fresh,
                logs = (listOf(
                    entry("[NN] Activación cambiada a ${activation.name}. Parámetros reiniciados.")
                ) + state.logs).take(30)
            )
        }
    }

    fun updateLearningRate(value: Float) {
        val clamped = value.toDouble().coerceIn(0.01, 1.50)
        _uiState.update { state ->
            state.copy(training = state.training.copy(learningRate = clamped))
        }
    }

    fun toggleTraining() {
        val current = _uiState.value.training
        if (current.isRunning) {
            stopTrainingLoop()
            _uiState.update { state ->
                state.copy(
                    training = state.training.copy(isRunning = false),
                    logs = (listOf(
                        entry("[NN] Pausado en época ${state.training.epoch} (MSE=${fmt(state.training.loss)}).")
                    ) + state.logs).take(30)
                )
            }
            return
        }

        if (current.hasOverflowed || current.epoch >= current.maxEpochs) return

        _uiState.update { state ->
            state.copy(
                training = state.training.copy(isRunning = true),
                logs = (listOf(
                    entry("[NN] Entrenamiento iniciado (α=${fmt2(state.training.learningRate)}).")
                ) + state.logs).take(30)
            )
        }

        trainingJob = viewModelScope.launch {
            while (true) {
                var shouldStop = false
                var overflowTriggered = false
                var reachedEnd = false
                var endEpoch = 0
                var endLoss = 0.0

                _uiState.update { state ->
                    val next = SingleNeuronTrainer.step(state.training)
                    if (!next.isRunning) {
                        shouldStop = true
                        overflowTriggered = next.hasOverflowed
                        reachedEnd = !next.hasOverflowed && next.epoch >= next.maxEpochs
                        endEpoch = next.epoch
                        endLoss = next.loss
                    }
                    state.copy(training = next)
                }

                if (shouldStop) {
                    if (overflowTriggered) {
                        appendLog("[WARN] Inestabilidad numérica en época $endEpoch; baja α y reinicia.")
                    } else if (reachedEnd) {
                        appendLog("[NN] Límite de $endEpoch épocas alcanzado (MSE=${fmt(endLoss)}).")
                    }
                    break
                }
                delay(75L)
            }
        }
    }

    fun stepTrainingOnce() {
        stopTrainingLoop()
        _uiState.update { state ->
            val next = SingleNeuronTrainer.step(state.training.copy(isRunning = false))
            val msg = if (next.hasOverflowed) {
                "[WARN] Inestabilidad numérica detectada al actualizar pesos."
            } else {
                "[NN] Época ${next.epoch}: MSE=${fmt(next.loss)}, w=${fmt2(next.weight)}, b=${fmt2(next.bias)}"
            }
            state.copy(
                training = next,
                logs = (listOf(entry(msg)) + state.logs).take(30)
            )
        }
    }

    fun resetTraining() {
        stopTrainingLoop()
        _uiState.update { state ->
            val resetState = SingleNeuronTrainer.createInitialState(
                activation = state.training.activation,
                learningRate = state.training.learningRate
            )
            state.copy(
                training = resetState,
                logs = (listOf(entry("[NN] Entrenamiento reiniciado.")) + state.logs).take(30)
            )
        }
    }

    fun clearLogs() {
        _uiState.update { state ->
            state.copy(
                logs = listOf(entry("[SYS] Registro local limpiado."))
            )
        }
    }

    private fun stopTrainingLoop() {
        trainingJob?.cancel()
        trainingJob = null
    }

    private fun appendLog(message: String) {
        _uiState.update { state ->
            state.copy(logs = (listOf(entry(message)) + state.logs).take(30))
        }
    }

    private fun startLocalSampleSignal() {
        viewModelScope.launch {
            while (true) {
                delay(2000L)
                val nextVal = 97.05f + (Random.nextFloat() - 0.5f) * 0.1f
                _uiState.update { state ->
                    state.copy(signalPoints = state.signalPoints.drop(1) + nextVal)
                }
            }
        }
    }

    private fun entry(message: String): LogEntry = LogEntry(
        timestamp = timeFormat.format(Date()),
        message = message
    )

    private fun fmt(value: Double): String =
        if (value.isFinite()) String.format(Locale.US, "%.4f", value) else "Inf/NaN"

    private fun fmt2(value: Double): String =
        if (value.isFinite()) String.format(Locale.US, "%.2f", value) else "Inf/NaN"

    override fun onCleared() {
        stopTrainingLoop()
        super.onCleared()
    }
}
