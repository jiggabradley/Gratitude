package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DailyIntention
import com.example.data.GratitudeEntry
import com.example.data.GratitudePromptResult
import com.example.data.GratitudePromptService
import com.example.data.IntentionCategory
import com.example.data.MoodOption
import com.example.data.PlanTier
import com.example.data.PlannerRepository
import com.example.data.SubscriptionStatus
import com.example.data.TimeSlot
import com.example.data.UserPreferences
import com.example.ui.theme.AppTheme
import com.google.firebase.firestore.FirebaseFirestoreException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>

  data class Success<T>(val data: T) : UiState<T>

  data class Error(val message: String) : UiState<Nothing>
}

sealed interface PromptUiState {
  data object Idle : PromptUiState

  data object Loading : PromptUiState

  data class Success(val result: GratitudePromptResult) : PromptUiState

  data class Error(val message: String) : PromptUiState
}

class PlannerViewModel(
  private val repository: PlannerRepository,
  private val promptService: GratitudePromptService,
  private val currentUserId: String,
) : ViewModel() {

  private val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)

  val todayDateKey: String = dateFormatter.format(Date())

  private val _selectedDateKey = MutableStateFlow(todayDateKey)
  val selectedDateKey: StateFlow<String> = _selectedDateKey.asStateFlow()

  private val _promptState = MutableStateFlow<PromptUiState>(PromptUiState.Idle)
  val promptState: StateFlow<PromptUiState> = _promptState.asStateFlow()

  private val _statusMessage = MutableStateFlow<String?>(null)
  val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

  private val _isSaving = MutableStateFlow(false)
  val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

  val entriesState: StateFlow<UiState<List<GratitudeEntry>>> =
    repository
      .observeEntries(currentUserId)
      .map<List<GratitudeEntry>, UiState<List<GratitudeEntry>>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing entries", rootError)
        emit(UiState.Error(rootError.message ?: "Unable to load gratitude entries."))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val intentionsState: StateFlow<UiState<List<DailyIntention>>> =
    repository
      .observeIntentions(currentUserId)
      .map<List<DailyIntention>, UiState<List<DailyIntention>>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing intentions", rootError)
        emit(UiState.Error(rootError.message ?: "Unable to load daily intentions."))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val preferencesState: StateFlow<UiState<UserPreferences>> =
    repository
      .observePreferences(currentUserId)
      .map<UserPreferences, UiState<UserPreferences>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing preferences", rootError)
        emit(UiState.Error(rootError.message ?: "Unable to load preferences."))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  fun selectDate(dateKey: String) {
    _selectedDateKey.value = dateKey
  }

  fun shiftSelectedDate(deltaDays: Int) {
    val parsed =
      runCatching { dateFormatter.parse(_selectedDateKey.value) }.getOrNull() ?: Date()
    val cal = Calendar.getInstance().apply {
      time = parsed
      add(Calendar.DAY_OF_YEAR, deltaDays)
    }
    _selectedDateKey.value = dateFormatter.format(cal.time)
  }

  fun clearStatusMessage() {
    _statusMessage.value = null
  }

  fun showStatusMessage(message: String) {
    _statusMessage.value = message
  }

  fun saveEntry(
    dateKey: String,
    mood: MoodOption,
    gratitudeOne: String,
    gratitudeTwo: String,
    gratitudeThree: String,
    reflectionNote: String,
    promptUsed: String,
    energyScore: Int,
  ) {
    if (
      gratitudeOne.isBlank() &&
        gratitudeTwo.isBlank() &&
        gratitudeThree.isBlank() &&
        reflectionNote.isBlank()
    ) {
      _statusMessage.value = "Write at least one gratitude thought or reflection before saving."
      return
    }
    viewModelScope.launch {
      _isSaving.value = true
      val result =
        repository.saveEntry(
          dateKey = dateKey,
          mood = mood,
          gratitudeOne = gratitudeOne,
          gratitudeTwo = gratitudeTwo,
          gratitudeThree = gratitudeThree,
          reflectionNote = reflectionNote,
          promptUsed = promptUsed,
          energyScore = energyScore,
        )
      _isSaving.value = false
      result
        .onSuccess { _statusMessage.value = "Reflection saved for ${formatReadableDate(dateKey)}" }
        .onFailure {
          _statusMessage.value = it.localizedMessage ?: "Couldn't save reflection."
        }
    }
  }

  fun deleteEntry(entryId: String) {
    viewModelScope.launch {
      repository
        .deleteEntry(entryId)
        .onSuccess { _statusMessage.value = "Reflection deleted." }
        .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to delete entry." }
    }
  }

  fun addIntention(
    dateKey: String,
    title: String,
    timeSlot: TimeSlot,
    category: IntentionCategory,
  ) {
    val trimmed = title.trim()
    if (trimmed.isEmpty()) {
      _statusMessage.value = "Please enter an intention title."
      return
    }
    viewModelScope.launch {
      repository
        .addIntention(dateKey, trimmed, timeSlot, category)
        .onSuccess { _statusMessage.value = "Added intention to ${timeSlot.label}." }
        .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not add intention." }
    }
  }

  fun toggleIntention(intention: DailyIntention) {
    viewModelScope.launch {
      repository
        .toggleIntention(intention.id, !intention.completed)
        .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not update intention." }
    }
  }

  fun deleteIntention(intentionId: String) {
    viewModelScope.launch {
      repository
        .deleteIntention(intentionId)
        .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not remove intention." }
    }
  }

  fun generatePersonalizedPrompt(
    mood: MoodOption,
    energyScore: Int,
    focusContext: String,
  ) {
    val entries = (entriesState.value as? UiState.Success)?.data.orEmpty()
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val timeOfDayLabel =
      when {
        hour < 12 -> "Morning"
        hour < 17 -> "Afternoon"
        else -> "Evening"
      }

    viewModelScope.launch {
      _promptState.value = PromptUiState.Loading
      try {
        val result =
          promptService.generatePersonalizedPrompt(
            mood = mood,
            energyScore = energyScore,
            recentEntries = entries,
            focusContext = focusContext,
            timeOfDayLabel = timeOfDayLabel,
          )
        _promptState.value = PromptUiState.Success(result)
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Prompt generation timed out", e)
        _promptState.value =
          PromptUiState.Error("Prompt generation timed out. Please try again in a moment.")
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Prompt generation failed", e)
        _promptState.value =
          PromptUiState.Error(e.localizedMessage ?: "Unable to generate personalized prompt.")
      }
    }
  }

  fun startPlusTrial(
    planTier: PlanTier,
    currentPrefs: UserPreferences,
  ) {
    val targetTier = if (planTier == PlanTier.FREE) PlanTier.PLUS_YEARLY else planTier
    val currentTheme = AppTheme.fromId(currentPrefs.selectedThemeId)
    viewModelScope.launch {
      repository
        .updateSubscription(
          planTier = targetTier,
          status = SubscriptionStatus.TRIAL,
          autoRenew = true,
          billingCycleNote = "7-day free trial active • ${targetTier.priceLabel}",
          selectedTheme = currentTheme,
        )
        .onSuccess {
          _statusMessage.value = "Welcome to Gratitude Plus! Analytics & exclusive themes unlocked."
        }
        .onFailure {
          _statusMessage.value = it.localizedMessage ?: "Could not start trial."
        }
    }
  }

  fun subscribeToPlan(
    planTier: PlanTier,
    currentPrefs: UserPreferences,
  ) {
    val currentTheme = AppTheme.fromId(currentPrefs.selectedThemeId)
    viewModelScope.launch {
      if (planTier == PlanTier.FREE) {
        repository
          .updateSubscription(
            planTier = PlanTier.FREE,
            status = SubscriptionStatus.FREE,
            autoRenew = false,
            billingCycleNote = "Basic planner & Morning Linen theme included",
            selectedTheme = AppTheme.MORNING_LINEN,
          )
          .onSuccess { _statusMessage.value = "Switched to Free Essential plan." }
          .onFailure { _statusMessage.value = it.localizedMessage ?: "Update failed." }
      } else {
        repository
          .updateSubscription(
            planTier = planTier,
            status = SubscriptionStatus.ACTIVE,
            autoRenew = true,
            billingCycleNote = "Active • ${planTier.priceLabel}",
            selectedTheme = currentTheme,
          )
          .onSuccess {
            _statusMessage.value = "${planTier.displayName} activated!"
          }
          .onFailure { _statusMessage.value = it.localizedMessage ?: "Activation failed." }
      }
    }
  }

  fun cancelAutoRenew(currentPrefs: UserPreferences) {
    val tier = currentPrefs.planTierEnum()
    if (tier == PlanTier.FREE) return
    val currentTheme = AppTheme.fromId(currentPrefs.selectedThemeId)
    viewModelScope.launch {
      repository
        .updateSubscription(
          planTier = tier,
          status = SubscriptionStatus.CANCELLED,
          autoRenew = false,
          billingCycleNote = "Cancelled • Plus access active until end of cycle",
          selectedTheme = currentTheme,
        )
        .onSuccess {
          _statusMessage.value = "Auto-renewal cancelled. Plus perks remain active until cycle end."
        }
        .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not cancel renewal." }
    }
  }

  fun resumeAutoRenew(currentPrefs: UserPreferences) {
    val tier =
      if (currentPrefs.planTierEnum() == PlanTier.FREE) PlanTier.PLUS_MONTHLY
      else currentPrefs.planTierEnum()
    val currentTheme = AppTheme.fromId(currentPrefs.selectedThemeId)
    viewModelScope.launch {
      repository
        .updateSubscription(
          planTier = tier,
          status = SubscriptionStatus.ACTIVE,
          autoRenew = true,
          billingCycleNote = "Active • ${tier.priceLabel}",
          selectedTheme = currentTheme,
        )
        .onSuccess { _statusMessage.value = "Subscription renewal restored." }
        .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not restore renewal." }
    }
  }

  fun selectTheme(
    theme: AppTheme,
    currentPrefs: UserPreferences,
    onRequiresPlus: () -> Unit,
  ) {
    if (theme.isPlusOnly && !currentPrefs.hasPlusAccess()) {
      onRequiresPlus()
      return
    }
    viewModelScope.launch {
      repository
        .updateSelectedTheme(theme, currentPrefs)
        .onSuccess { _statusMessage.value = "${theme.displayName} theme applied." }
        .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not apply theme." }
    }
  }

  fun calculateStreak(entries: List<GratitudeEntry>): Int {
    if (entries.isEmpty()) return 0
    val entryDates = entries.map { it.dateKey }.toSet()
    val cal = Calendar.getInstance()
    var streak = 0
    val todayKey = dateFormatter.format(cal.time)
    if (!entryDates.contains(todayKey)) {
      cal.add(Calendar.DAY_OF_YEAR, -1)
    }
    while (entryDates.contains(dateFormatter.format(cal.time))) {
      streak++
      cal.add(Calendar.DAY_OF_YEAR, -1)
    }
    return streak
  }

  fun formatReadableDate(dateKey: String): String {
    if (dateKey == todayDateKey) return "Today"
    val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    if (dateKey == dateFormatter.format(cal.time)) return "Yesterday"
    val parsed = runCatching { dateFormatter.parse(dateKey) }.getOrNull() ?: return dateKey
    return SimpleDateFormat("EEE, MMM d", Locale.US).format(parsed)
  }

  private companion object {
    const val TAG = "PlannerVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
