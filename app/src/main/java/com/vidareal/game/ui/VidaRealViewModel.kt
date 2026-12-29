package com.vidareal.game.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vidareal.game.BuildConfig
import com.vidareal.game.data.VidaRepository
import com.vidareal.game.domain.VidaEngine
import com.vidareal.game.model.Gender
import com.vidareal.game.model.LifeState
import com.vidareal.game.model.YearSummary
import com.vidareal.game.util.AppUpdateChecker
import com.vidareal.game.util.SoundFxManager
import com.vidareal.game.util.UpdateCheckResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class VidaRealViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = VidaRepository(application.applicationContext)

    private val _state = MutableStateFlow(LifeState())
    val state: StateFlow<LifeState> = _state.asStateFlow()

    private val _feedback = MutableStateFlow<String?>(null)
    val feedback: StateFlow<String?> = _feedback.asStateFlow()

    private val _yearSummary = MutableStateFlow<YearSummary?>(null)
    val yearSummary: StateFlow<YearSummary?> = _yearSummary.asStateFlow()

    private val _updateStatus = MutableStateFlow<UpdateCheckResult?>(null)
    val updateStatus: StateFlow<UpdateCheckResult?> = _updateStatus.asStateFlow()

    private val _isCheckingUpdate = MutableStateFlow(false)
    val isCheckingUpdate: StateFlow<Boolean> = _isCheckingUpdate.asStateFlow()

    private val _isDownloadingUpdate = MutableStateFlow(false)
    val isDownloadingUpdate: StateFlow<Boolean> = _isDownloadingUpdate.asStateFlow()

    private val _downloadProgress = MutableStateFlow(0f)
    val downloadProgress: StateFlow<Float> = _downloadProgress.asStateFlow()

    private val _startupUpdatePrompt = MutableStateFlow<UpdateCheckResult.UpdateAvailable?>(null)
    val startupUpdatePrompt: StateFlow<UpdateCheckResult.UpdateAvailable?> = _startupUpdatePrompt.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = repo.lifeStateFlow.first()
            _state.value = loaded
            SoundFxManager.enabled = loaded.soundEnabled
        }
        checkForUpdatesSilentlyOnLaunch()
    }

    private fun checkForUpdatesSilentlyOnLaunch() {
        viewModelScope.launch {
            delay(1_400)
            val result = AppUpdateChecker.checkForUpdate(BuildConfig.VERSION_NAME)
            _updateStatus.value = result
            if (result is UpdateCheckResult.UpdateAvailable) {
                _startupUpdatePrompt.value = result
            }
        }
    }

    fun dismissStartupUpdatePrompt() {
        _startupUpdatePrompt.value = null
    }

    fun checkForUpdatesManual() {
        if (_isCheckingUpdate.value) return
        viewModelScope.launch {
            _isCheckingUpdate.value = true
            val result = AppUpdateChecker.checkForUpdate(BuildConfig.VERSION_NAME)
            _updateStatus.value = result
            _isCheckingUpdate.value = false
            when (result) {
                is UpdateCheckResult.UpdateAvailable -> {
                    _startupUpdatePrompt.value = result
                    showFeedback("Nova versão v${result.latestVersion} disponível!")
                }
                is UpdateCheckResult.UpToDate -> showFeedback("Você já está na versão mais recente (v${result.currentVersion}).")
                is UpdateCheckResult.Error -> showFeedback(result.message)
            }
        }
    }

    fun downloadAndInstallUpdate(downloadUrl: String) {
        if (_isDownloadingUpdate.value) return
        viewModelScope.launch {
            _isDownloadingUpdate.value = true
            _downloadProgress.value = 0f
            val ctx = getApplication<Application>().applicationContext
            val res = AppUpdateChecker.downloadApkInApp(ctx, downloadUrl) { p ->
                _downloadProgress.value = p
            }
            _isDownloadingUpdate.value = false
            res.onSuccess { file ->
                val launched = AppUpdateChecker.launchApkInstaller(ctx, file)
                if (!launched) {
                    showFeedback("Ative 'Instalar apps desconhecidos' para VIDA REAL e toque novamente.")
                } else {
                    _startupUpdatePrompt.value = null
                }
            }.onFailure { err ->
                showFeedback(err.message ?: "Falha ao baixar atualização.")
            }
        }
    }

    private fun updateAndSave(newState: LifeState) {
        _state.value = newState
        SoundFxManager.enabled = newState.soundEnabled
        viewModelScope.launch {
            repo.saveState(newState)
        }
    }

    fun showFeedback(message: String) {
        _feedback.value = message
        viewModelScope.launch {
            delay(3_000)
            if (_feedback.value == message) {
                _feedback.value = null
            }
        }
    }

    fun completeOnboarding(name: String, gender: Gender, city: String) {
        val cleanName = name.trim().ifBlank { "Alex Silva" }
        val updated = _state.value.copy(
            playerName = cleanName,
            gender = gender,
            city = city,
            hasSeenOnboarding = true
        )
        SoundFxManager.playLevelUp()
        updateAndSave(updated)
        showFeedback("Bem-vindo(a) à sua nova vida em $city!")
    }

    fun updateProfile(name: String, gender: Gender, city: String) {
        val cleanName = name.trim().ifBlank { _state.value.playerName }
        updateAndSave(_state.value.copy(playerName = cleanName, gender = gender, city = city))
        showFeedback("Perfil atualizado!")
    }

    fun chooseDilemma(chooseRight: Boolean) {
        val (next, msg) = VidaEngine.resolveDilemma(_state.value, chooseRight)
        SoundFxManager.playSwipePop()
        updateAndSave(next)
        showFeedback(msg)
    }

    fun advanceYear() {
        if (_state.value.isGameOver) return
        val (next, summary) = VidaEngine.advanceYear(_state.value)
        SoundFxManager.playYearBell()
        updateAndSave(next)
        _yearSummary.value = summary
    }

    fun dismissYearSummary() {
        _yearSummary.value = null
    }

    fun enrollCourse(courseId: String) {
        val (next, msg) = VidaEngine.enrollCourse(_state.value, courseId)
        if (next != _state.value) {
            SoundFxManager.playLevelUp()
            updateAndSave(next)
        }
        showFeedback(msg)
    }

    fun applyForJob(jobId: String) {
        val (next, msg) = VidaEngine.applyForJob(_state.value, jobId)
        if (next != _state.value) {
            SoundFxManager.playLevelUp()
            updateAndSave(next)
        }
        showFeedback(msg)
    }

    fun workExtra() {
        val (next, msg) = VidaEngine.workExtra(_state.value)
        if (next != _state.value) {
            SoundFxManager.playCashChime()
            updateAndSave(next)
        }
        showFeedback(msg)
    }

    fun requestPromotion() {
        val (next, msg) = VidaEngine.requestPromotion(_state.value)
        if (next != _state.value) {
            if (next.jobLevel > _state.value.jobLevel) SoundFxManager.playLevelUp()
            updateAndSave(next)
        }
        showFeedback(msg)
    }

    fun investMoney(investmentId: String, amount: Long) {
        val (next, msg) = VidaEngine.investMoney(_state.value, investmentId, amount)
        if (next != _state.value) {
            SoundFxManager.playCashChime()
            updateAndSave(next)
        }
        showFeedback(msg)
    }

    fun withdrawInvestment(investmentId: String, amount: Long) {
        val (next, msg) = VidaEngine.withdrawInvestment(_state.value, investmentId, amount)
        if (next != _state.value) {
            SoundFxManager.playCashChime()
            updateAndSave(next)
        }
        showFeedback(msg)
    }

    fun buyAsset(assetId: String) {
        val (next, msg) = VidaEngine.buyAsset(_state.value, assetId)
        if (next != _state.value) {
            SoundFxManager.playLevelUp()
            updateAndSave(next)
        }
        showFeedback(msg)
    }

    fun interactWithPerson(personId: String, action: String) {
        val (next, msg) = VidaEngine.interactWithPerson(_state.value, personId, action)
        if (next != _state.value) {
            SoundFxManager.playSwipePop()
            updateAndSave(next)
        }
        showFeedback(msg)
    }

    fun meetNewPerson() {
        val (next, msg) = VidaEngine.meetNewPerson(_state.value)
        if (next != _state.value) {
            SoundFxManager.playSwipePop()
            updateAndSave(next)
        }
        showFeedback(msg)
    }

    fun doSelfCare(action: String) {
        val (next, msg) = VidaEngine.doSelfCare(_state.value, action)
        if (next != _state.value) {
            SoundFxManager.playSwipePop()
            updateAndSave(next)
        }
        showFeedback(msg)
    }

    fun toggleSound(enabled: Boolean) {
        SoundFxManager.enabled = enabled
        updateAndSave(_state.value.copy(soundEnabled = enabled))
    }

    fun toggleHaptics(enabled: Boolean) {
        updateAndSave(_state.value.copy(hapticsEnabled = enabled))
    }

    fun restartLife() {
        val prev = _state.value
        val fresh = LifeState(
            playerName = prev.playerName,
            gender = prev.gender,
            city = prev.city,
            soundEnabled = prev.soundEnabled,
            hapticsEnabled = prev.hapticsEnabled,
            hasSeenOnboarding = true,
            livesCompleted = prev.livesCompleted,
            bestNetWorth = prev.bestNetWorth
        )
        _yearSummary.value = null
        SoundFxManager.playLevelUp()
        updateAndSave(fresh)
        showFeedback("Nova vida iniciada aos 18 anos!")
    }

    fun exportBackupKey(): String = repo.exportBackupKey(_state.value)

    fun importBackupKey(key: String) {
        repo.importBackupKey(key)
            .onSuccess { restored ->
                updateAndSave(restored)
                showFeedback("Progresso restaurado com sucesso!")
            }
            .onFailure { err ->
                showFeedback(err.message ?: "Chave de backup inválida.")
            }
    }
}
