package com.example.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.PersonaSoundEngine
import com.example.data.PersonaRepository
import com.example.model.BondSortOption
import com.example.model.DayPeriod
import com.example.model.MainTab
import com.example.model.PersonaThemeMode
import com.example.model.SocialLink
import com.example.model.SocialStat
import com.example.model.StatDefinition
import com.example.model.UiState
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ContractCeremonyMode {
  NEW_BOND,
  MAX_RANK_10
}

data class RankUpCelebration(
  val linkId: String,
  val newRank: Int,
  val arcana: String,
  val role: String,
  val name: String,
  val isInitialCreation: Boolean = false
)

data class ContractCeremonyState(
  val arcana: String,
  val mode: ContractCeremonyMode,
  val followUpRankUp: RankUpCelebration? = null,
  val pendingMemoryAfter: RankUpCelebration? = null
)

class PersonaViewModel(
  private val repository: PersonaRepository,
  private val soundEngine: PersonaSoundEngine,
  private val currentUserId: String
) : ViewModel() {

  private val _selectedTab = MutableStateFlow(MainTab.STATUS)
  val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _sortOption = MutableStateFlow(BondSortOption.RECENT)
  val sortOption: StateFlow<BondSortOption> = _sortOption.asStateFlow()

  private val _activeDetailId = MutableStateFlow<String?>(null)
  val activeDetailId: StateFlow<String?> = _activeDetailId.asStateFlow()

  private val _contractCeremony = MutableStateFlow<ContractCeremonyState?>(null)
  val contractCeremony: StateFlow<ContractCeremonyState?> = _contractCeremony.asStateFlow()

  private val _rankUpCelebration = MutableStateFlow<RankUpCelebration?>(null)
  val rankUpCelebration: StateFlow<RankUpCelebration?> = _rankUpCelebration.asStateFlow()

  private val _eventMemoryTarget = MutableStateFlow<RankUpCelebration?>(null)
  val eventMemoryTarget: StateFlow<RankUpCelebration?> = _eventMemoryTarget.asStateFlow()

  private val _timeSlashPeriod = MutableStateFlow<DayPeriod?>(null)
  val timeSlashPeriod: StateFlow<DayPeriod?> = _timeSlashPeriod.asStateFlow()

  private val _toastMessage = MutableStateFlow<String?>(null)
  val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

  private val _hasCustomAudio = MutableStateFlow(soundEngine.hasCustomContractAudio())
  val hasCustomAudio: StateFlow<Boolean> = _hasCustomAudio.asStateFlow()

  private var simulatedPeriodIndex = 2

  val themeMode: StateFlow<PersonaThemeMode> = repository.observeUserSettings(currentUserId)
    .map { settings -> PersonaThemeMode.fromKey(settings?.theme) }
    .catch { error ->
      val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (firestoreError == null && error is CancellationException) throw error
      Log.w(TAG, "Error observing user settings", firestoreError ?: error)
      emit(PersonaThemeMode.P3)
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
      initialValue = PersonaThemeMode.P3
    )

  val socialLinksState: StateFlow<UiState<List<SocialLink>>> = repository.observeSocialLinks(currentUserId)
    .map<List<SocialLink>, UiState<List<SocialLink>>> { links -> UiState.Success(links) }
    .catch { error ->
      val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (firestoreError == null && error is CancellationException) throw error
      val rootError = firestoreError ?: error
      Log.w(TAG, "Error observing social links", rootError)
      emit(UiState.Error(rootError.message ?: "Failed to load Social Links"))
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
      initialValue = UiState.Loading
    )

  val socialStatsRaw: StateFlow<List<SocialStat>> = repository.observeSocialStats(currentUserId)
    .catch { error ->
      val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (firestoreError == null && error is CancellationException) throw error
      Log.w(TAG, "Error observing social stats", firestoreError ?: error)
      emit(emptyList())
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
      initialValue = emptyList()
    )

  val activeThemeStats: StateFlow<Map<String, SocialStat>> = combine(
    themeMode,
    socialStatsRaw
  ) { mode, stats ->
    stats.filter { it.themeKey == mode.key }.associateBy { it.statName }
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
    initialValue = emptyMap()
  )

  val filteredLinks: StateFlow<List<SocialLink>> = combine(
    socialLinksState,
    _searchQuery,
    _sortOption
  ) { state, query, sort ->
    val links = (state as? UiState.Success)?.data ?: emptyList()
    val q = query.trim().lowercase()
    val filtered = if (q.isEmpty()) {
      links
    } else {
      links.filter {
        it.name.lowercase().contains(q) ||
          it.arcana.lowercase().contains(q) ||
          it.role.lowercase().contains(q)
      }
    }
    when (sort) {
      BondSortOption.RECENT -> filtered.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
      BondSortOption.RANK_DESC -> filtered.sortedByDescending { it.rankInt }
      BondSortOption.RANK_ASC -> filtered.sortedBy { it.rankInt }
      BondSortOption.ARCANA -> filtered.sortedBy { it.arcana }
    }
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
    initialValue = emptyList()
  )

  val recentLinks: StateFlow<List<SocialLink>> = socialLinksState
    .map { state ->
      val links = (state as? UiState.Success)?.data ?: emptyList()
      links.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }.take(3)
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
      initialValue = emptyList()
    )

  val activeDetailLink: StateFlow<SocialLink?> = combine(
    socialLinksState,
    _activeDetailId
  ) { state, detailId ->
    if (detailId == null) null
    else (state as? UiState.Success)?.data?.firstOrNull { it.id == detailId }
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
    initialValue = null
  )

  fun selectTab(tab: MainTab) {
    _selectedTab.value = tab
  }

  fun updateSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun updateSortOption(option: BondSortOption) {
    _sortOption.value = option
  }

  fun openDetail(linkId: String) {
    _activeDetailId.value = linkId
  }

  fun closeDetail() {
    _activeDetailId.value = null
  }

  fun setTheme(mode: PersonaThemeMode) {
    viewModelScope.launch {
      repository.saveTheme(currentUserId, mode)
        .onSuccess { showToast("${mode.displayName.uppercase()} ACTIVE") }
        .onFailure { showToast(it.localizedMessage ?: "Failed to save theme") }
    }
  }

  fun addBond(
    name: String,
    role: String,
    arcana: String,
    rank: Int,
    description: String
  ) {
    val cleanRank = rank.coerceIn(1, 10)
    val cleanRole = role.trim().ifBlank { "Companion" }
    val cleanName = name.trim()
    viewModelScope.launch {
      repository.addSocialLink(currentUserId, cleanName, cleanRole, arcana, cleanRank, description)
        .onSuccess { newId ->
          soundEngine.playContractAwakening()
          _contractCeremony.value = ContractCeremonyState(
            arcana = arcana,
            mode = ContractCeremonyMode.NEW_BOND,
            followUpRankUp = RankUpCelebration(
              linkId = newId,
              newRank = cleanRank,
              arcana = arcana,
              role = cleanRole,
              name = cleanName,
              isInitialCreation = true
            )
          )
        }
        .onFailure {
          showToast(it.localizedMessage ?: "Failed to create Social Link")
        }
    }
  }

  fun updateBond(
    link: SocialLink,
    name: String,
    role: String,
    arcana: String,
    rank: Int,
    description: String
  ) {
    viewModelScope.launch {
      repository.updateSocialLink(
        userId = currentUserId,
        linkId = link.id,
        name = name,
        role = role,
        arcana = arcana,
        rank = rank.coerceIn(1, 10),
        description = description,
        latestEventNote = link.latestEventNote
      ).onSuccess {
        showToast("BOND UPDATED")
      }.onFailure {
        showToast(it.localizedMessage ?: "Failed to update Social Link")
      }
    }
  }

  fun severBond(linkId: String) {
    viewModelScope.launch {
      repository.deleteSocialLink(currentUserId, linkId)
        .onSuccess {
          if (_activeDetailId.value == linkId) _activeDetailId.value = null
          showToast("BOND SEVERED")
        }
        .onFailure {
          showToast(it.localizedMessage ?: "Failed to sever bond")
        }
    }
  }

  fun triggerRankUp(link: SocialLink) {
    if (link.rankInt >= 10) {
      showToast("MAX RANK REACHED")
      return
    }
    val nextRank = (link.rankInt + 1).coerceAtMost(10)
    viewModelScope.launch {
      repository.rankUpSocialLink(
        userId = currentUserId,
        linkId = link.id,
        newRank = nextRank,
        latestEventNote = link.latestEventNote
      ).onSuccess {
        soundEngine.playRankUpFanfare()
        _rankUpCelebration.value = RankUpCelebration(
          linkId = link.id,
          newRank = nextRank,
          arcana = link.arcana,
          role = link.role.ifBlank { link.name },
          name = link.name,
          isInitialCreation = false
        )
      }.onFailure {
        showToast(it.localizedMessage ?: "Failed to rank up bond")
      }
    }
  }

  fun dismissRankUpSplash() {
    val celebration = _rankUpCelebration.value
    _rankUpCelebration.value = null
    if (celebration != null) {
      if (celebration.newRank >= 10) {
        // Rank 10 Maxed Awakening hits only after hitting rank 10!
        soundEngine.playContractAwakening()
        _contractCeremony.value = ContractCeremonyState(
          arcana = celebration.arcana,
          mode = ContractCeremonyMode.MAX_RANK_10,
          pendingMemoryAfter = if (celebration.isInitialCreation) null else celebration
        )
      } else if (!celebration.isInitialCreation) {
        _eventMemoryTarget.value = celebration
      }
    }
  }

  fun submitEventMemory(note: String) {
    val target = _eventMemoryTarget.value
    _eventMemoryTarget.value = null
    val trimmed = note.trim()
    if (target != null && trimmed.isNotEmpty()) {
      viewModelScope.launch {
        repository.rankUpSocialLink(
          userId = currentUserId,
          linkId = target.linkId,
          newRank = target.newRank,
          latestEventNote = trimmed
        ).onSuccess {
          showToast("RANK UP MEMORY RECORDED")
        }.onFailure {
          showToast(it.localizedMessage ?: "Failed to save memory")
        }
      }
    }
  }

  fun skipEventMemory() {
    _eventMemoryTarget.value = null
  }

  fun trainStat(definition: StatDefinition, currentStat: SocialStat?) {
    val mode = themeMode.value
    val currentRank = (currentStat?.rankInt ?: 1).coerceIn(1, definition.maxRank)
    if (currentRank >= definition.maxRank) return

    var nextPoints = (currentStat?.pointsInt ?: 0) + 1
    var nextRank = currentRank
    var leveledUp = false

    if (nextPoints >= definition.pointsPerRank) {
      nextPoints = 0
      nextRank = (currentRank + 1).coerceAtMost(definition.maxRank)
      leveledUp = true
    }

    soundEngine.playStatUpChime()
    if (leveledUp) {
      showToast("${definition.name.uppercase()} LEVEL UP!")
    }

    viewModelScope.launch {
      repository.upsertSocialStat(
        userId = currentUserId,
        theme = mode,
        statName = definition.name,
        rank = nextRank,
        points = nextPoints
      ).onFailure {
        showToast(it.localizedMessage ?: "Failed to save stat training")
      }
    }
  }

  fun playContractVow(arcana: String, isMaxRank: Boolean = false) {
    soundEngine.playContractAwakening()
    _contractCeremony.value = ContractCeremonyState(
      arcana = arcana,
      mode = if (isMaxRank) ContractCeremonyMode.MAX_RANK_10 else ContractCeremonyMode.NEW_BOND
    )
  }

  fun dismissContractScene() {
    val current = _contractCeremony.value
    _contractCeremony.value = null
    soundEngine.stopContractAudio()

    if (current?.followUpRankUp != null) {
      soundEngine.playRankUpFanfare()
      _rankUpCelebration.value = current.followUpRankUp
    } else if (current?.pendingMemoryAfter != null) {
      _eventMemoryTarget.value = current.pendingMemoryAfter
    }
  }

  fun triggerTimeTransition() {
    val periods = DayPeriod.entries
    simulatedPeriodIndex = (simulatedPeriodIndex + 1) % periods.size
    val period = periods[simulatedPeriodIndex]
    _timeSlashPeriod.value = period
    soundEngine.playSlashTransition()
    viewModelScope.launch {
      delay(1650L)
      if (_timeSlashPeriod.value == period) {
        _timeSlashPeriod.value = null
      }
    }
  }

  fun saveCustomAudio(uri: Uri) {
    viewModelScope.launch {
      val saved = soundEngine.saveCustomContractAudio(uri)
      _hasCustomAudio.value = saved
      if (saved) {
        showToast("CONTRACT AUDIO SAVED!")
      } else {
        showToast("COULD NOT LOAD AUDIO FILE")
      }
    }
  }

  fun clearCustomAudio() {
    soundEngine.clearCustomContractAudio()
    _hasCustomAudio.value = false
    showToast("REVERTED TO BUNDLED VOICE")
  }

  fun previewContractAudio() {
    soundEngine.playContractAwakening()
  }

  fun buildBackupJson(): String {
    val links = (socialLinksState.value as? UiState.Success)?.data ?: emptyList()
    return repository.buildBackupJson(themeMode.value, links, socialStatsRaw.value)
  }

  fun importBackupJson(jsonText: String) {
    viewModelScope.launch {
      repository.importBackupJson(currentUserId, jsonText)
        .onSuccess {
          showToast("BACKUP RESTORED SUCCESSFULLY!")
        }
        .onFailure {
          showToast("INVALID OR UNREADABLE BACKUP JSON")
        }
    }
  }

  fun resetAllData() {
    viewModelScope.launch {
      repository.resetAllUserData(currentUserId)
        .onSuccess {
          _activeDetailId.value = null
          showToast("DATA PURGED")
        }
        .onFailure {
          showToast(it.localizedMessage ?: "Failed to reset data")
        }
    }
  }

  fun showToast(message: String) {
    _toastMessage.value = message
    viewModelScope.launch {
      delay(2300L)
      if (_toastMessage.value == message) {
        _toastMessage.value = null
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundEngine.stopContractAudio()
  }

  private companion object {
    const val TAG = "PersonaVM"
    const val STOP_TIMEOUT_MS = 5000L
  }
}
