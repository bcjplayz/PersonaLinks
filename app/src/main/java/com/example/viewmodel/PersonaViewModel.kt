package com.example.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.PersonaMusicPlayer
import com.example.audio.PersonaSoundEngine
import com.example.data.AppPreferences
import com.example.data.CalendarCountdownHelper
import com.example.data.CalendarEventsRepository
import com.example.data.CalendarReminderSnapshot
import com.example.data.OstCatalogRepository
import com.example.data.OstLibraryManager
import com.example.data.PersonaRepository
import com.example.model.BondSortOption
import com.example.model.DayPeriod
import com.example.model.LunarClockHelper
import com.example.model.MainTab
import com.example.model.MidnightTvBlurb
import com.example.model.MusicPlaybackUiState
import com.example.model.OfflineOstRecord
import com.example.model.OstAlbumSummary
import com.example.model.OstDownloadState
import com.example.model.OstLibrarySection
import com.example.model.OstPlaylist
import com.example.model.OstSectionKey
import com.example.model.OstSectionLoadState
import com.example.model.OstSourceType
import com.example.model.OstTrack
import com.example.model.OstVersionTier
import com.example.model.P4WeatherCondition
import com.example.model.PersonaThemeMode
import com.example.model.SocialLink
import com.example.model.SocialStat
import com.example.model.SocialStatsCatalog
import com.example.model.StatDefinition
import com.example.model.StatPulseEffect
import com.example.model.StatTask
import com.example.model.UiState
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Date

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
  val isInitialCreation: Boolean = false,
  val isPreviewOnly: Boolean = false
)

data class VelvetFortuneResult(
  val arcanaKey: String,
  val displayTitle: String,
  val fortuneText: String,
  val luckyStat: String
)

data class ContractCeremonyState(
  val arcana: String,
  val mode: ContractCeremonyMode,
  val hasVoice: Boolean = true,
  val followUpRankUp: RankUpCelebration? = null,
  val pendingMemoryAfter: RankUpCelebration? = null
)

data class ReverseCelebration(
  val linkId: String,
  val rank: Int,
  val arcana: String,
  val name: String
)

data class BrokenBondCelebration(
  val linkId: String,
  val rank: Int,
  val arcana: String,
  val role: String,
  val name: String
)

class PersonaViewModel(
  private val repository: PersonaRepository,
  private val soundEngine: PersonaSoundEngine,
  private val appPreferences: AppPreferences,
  private val calendarEventsRepository: CalendarEventsRepository,
  private val ostCatalogRepository: OstCatalogRepository,
  private val ostLibraryManager: OstLibraryManager,
  private val musicPlayer: PersonaMusicPlayer,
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

  private val _reverseCelebration = MutableStateFlow<ReverseCelebration?>(null)
  val reverseCelebration: StateFlow<ReverseCelebration?> = _reverseCelebration.asStateFlow()

  private val _brokenCelebration = MutableStateFlow<BrokenBondCelebration?>(null)
  val brokenCelebration: StateFlow<BrokenBondCelebration?> = _brokenCelebration.asStateFlow()

  private val _eventMemoryTarget = MutableStateFlow<RankUpCelebration?>(null)
  val eventMemoryTarget: StateFlow<RankUpCelebration?> = _eventMemoryTarget.asStateFlow()

  private val _timeSlashPeriod = MutableStateFlow<DayPeriod?>(null)
  val timeSlashPeriod: StateFlow<DayPeriod?> = _timeSlashPeriod.asStateFlow()

  private val _toastMessage = MutableStateFlow<String?>(null)
  val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

  private val _lastStatPulse = MutableStateFlow<StatPulseEffect?>(null)
  val lastStatPulse: StateFlow<StatPulseEffect?> = _lastStatPulse.asStateFlow()
  private var pulseCounter = 0L

  private val _hasCustomAudio = MutableStateFlow(soundEngine.hasCustomContractAudio())
  val hasCustomAudio: StateFlow<Boolean> = _hasCustomAudio.asStateFlow()

  private val _sfxEnabled = MutableStateFlow(soundEngine.sfxEnabled)
  val sfxEnabled: StateFlow<Boolean> = _sfxEnabled.asStateFlow()

  private val _bgmEnabled = MutableStateFlow(soundEngine.bgmEnabled)
  val bgmEnabled: StateFlow<Boolean> = _bgmEnabled.asStateFlow()

  private val _romanceRouteEnabled = MutableStateFlow(soundEngine.romanceRouteEnabled)
  val romanceRouteEnabled: StateFlow<Boolean> = _romanceRouteEnabled.asStateFlow()

  private val _allowDuplicateArcana = MutableStateFlow(appPreferences.allowDuplicateArcana)
  val allowDuplicateArcana: StateFlow<Boolean> = _allowDuplicateArcana.asStateFlow()

  private val _afterSchoolStartMinutes = MutableStateFlow(appPreferences.afterSchoolStartMinutes)
  val afterSchoolStartMinutes: StateFlow<Int> = _afterSchoolStartMinutes.asStateFlow()

  private val _developerSettingsEnabled = MutableStateFlow(appPreferences.developerSettingsEnabled)
  val developerSettingsEnabled: StateFlow<Boolean> = _developerSettingsEnabled.asStateFlow()

  private val _simulatedHourOverride = MutableStateFlow(appPreferences.simulatedHourOverride)
  val simulatedHourOverride: StateFlow<Int> = _simulatedHourOverride.asStateFlow()

  private val _forceDayTransitionOnResume = MutableStateFlow(appPreferences.forceDayTransitionOnResume)
  val forceDayTransitionOnResume: StateFlow<Boolean> = _forceDayTransitionOnResume.asStateFlow()

  private val _currentClockDate = MutableStateFlow(resolveEffectiveDate(Date(), appPreferences.simulatedHourOverride))
  val currentClockDate: StateFlow<Date> = _currentClockDate.asStateFlow()

  private val _darkHourStrikeActive = MutableStateFlow(false)
  val darkHourStrikeActive: StateFlow<Boolean> = _darkHourStrikeActive.asStateFlow()

  private val _dayTransitionTarget = MutableStateFlow<Date?>(null)
  val dayTransitionTarget: StateFlow<Date?> = _dayTransitionTarget.asStateFlow()

  private val _calendarModalVisible = MutableStateFlow(false)
  val calendarModalVisible: StateFlow<Boolean> = _calendarModalVisible.asStateFlow()

  private val _velvetFortune = MutableStateFlow<VelvetFortuneResult?>(null)
  val velvetFortune: StateFlow<VelvetFortuneResult?> = _velvetFortune.asStateFlow()

  private val _p4WeatherOverride = MutableStateFlow(P4WeatherCondition.fromKey(appPreferences.p4WeatherOverrideKey))
  val p4WeatherOverride: StateFlow<P4WeatherCondition> = _p4WeatherOverride.asStateFlow()

  private val _crtScanlinesEnabled = MutableStateFlow(appPreferences.crtScanlinesEnabled)
  val crtScanlinesEnabled: StateFlow<Boolean> = _crtScanlinesEnabled.asStateFlow()

  private val _midnightTvBlurb = MutableStateFlow<MidnightTvBlurb?>(null)
  val midnightTvBlurb: StateFlow<MidnightTvBlurb?> = _midnightTvBlurb.asStateFlow()

  private val _calendarSnapshot = MutableStateFlow(
    CalendarReminderSnapshot(
      hasCalendarPermission = calendarEventsRepository.hasCalendarPermission(),
      primaryReminder = CalendarCountdownHelper.upcomingAnnualMilestones(Date()).firstOrNull(),
      allReminders = CalendarCountdownHelper.upcomingAnnualMilestones(Date())
    )
  )
  val calendarSnapshot: StateFlow<CalendarReminderSnapshot> = _calendarSnapshot.asStateFlow()

  private val _selectedMusicGame = MutableStateFlow(PersonaThemeMode.P5)
  val selectedMusicGame: StateFlow<PersonaThemeMode> = _selectedMusicGame.asStateFlow()

  private val _selectedMusicVersion = MutableStateFlow(OstVersionTier.ORIGINAL)
  val selectedMusicVersion: StateFlow<OstVersionTier> = _selectedMusicVersion.asStateFlow()

  private val _musicSearchQuery = MutableStateFlow("")
  val musicSearchQuery: StateFlow<String> = _musicSearchQuery.asStateFlow()

  private val _showCustomTracksOnly = MutableStateFlow(false)
  val showCustomTracksOnly: StateFlow<Boolean> = _showCustomTracksOnly.asStateFlow()

  private val initialCachedCatalog = ostCatalogRepository.loadCachedCatalog()
  private val _ostCatalogBySection = MutableStateFlow(initialCachedCatalog)
  val ostCatalogBySection: StateFlow<Map<String, List<OstTrack>>> = _ostCatalogBySection.asStateFlow()

  private val _ostLoadStateBySection = MutableStateFlow<Map<String, OstSectionLoadState>>(
    initialCachedCatalog.mapValues { (_, tracks) ->
      val inferredSource = tracks.firstOrNull()?.sourceType ?: OstSourceType.ITUNES_PREVIEW
      OstSectionLoadState.Ready(fromCache = true, sourceType = inferredSource)
    }
  )
  val ostLoadStateBySection: StateFlow<Map<String, OstSectionLoadState>> = _ostLoadStateBySection.asStateFlow()

  private val _khinsiderActiveAlbumBySection = MutableStateFlow(ostCatalogRepository.loadSelectedKhinsiderAlbums())
  val khinsiderActiveAlbumBySection: StateFlow<Map<String, OstAlbumSummary>> = _khinsiderActiveAlbumBySection.asStateFlow()

  private val _khinsiderAlbumVariantsBySection = MutableStateFlow<Map<String, List<OstAlbumSummary>>>(emptyMap())
  val khinsiderAlbumVariantsBySection: StateFlow<Map<String, List<OstAlbumSummary>>> = _khinsiderAlbumVariantsBySection.asStateFlow()

  private val _khinsiderAlbumSearchResults = MutableStateFlow<List<OstAlbumSummary>>(emptyList())
  val khinsiderAlbumSearchResults: StateFlow<List<OstAlbumSummary>> = _khinsiderAlbumSearchResults.asStateFlow()

  private val _isSearchingKhinsiderAlbums = MutableStateFlow(false)
  val isSearchingKhinsiderAlbums: StateFlow<Boolean> = _isSearchingKhinsiderAlbums.asStateFlow()

  private val _ostRemoteSearchResults = MutableStateFlow<List<OstTrack>>(emptyList())
  val ostRemoteSearchResults: StateFlow<List<OstTrack>> = _ostRemoteSearchResults.asStateFlow()

  private val _ostRemoteSearching = MutableStateFlow(false)
  val ostRemoteSearching: StateFlow<Boolean> = _ostRemoteSearching.asStateFlow()

  private val _customOstTracks = MutableStateFlow(ostCatalogRepository.loadCustomTracks())
  val customOstTracks: StateFlow<List<OstTrack>> = _customOstTracks.asStateFlow()

  private val _backgroundAudioEnabled = MutableStateFlow(appPreferences.backgroundAudioEnabled)
  val backgroundAudioEnabled: StateFlow<Boolean> = _backgroundAudioEnabled.asStateFlow()

  private val _musicLibrarySection = MutableStateFlow(OstLibrarySection.ALL_OST)
  val musicLibrarySection: StateFlow<OstLibrarySection> = _musicLibrarySection.asStateFlow()

  private val _selectedPlaylistId = MutableStateFlow<String?>(null)
  val selectedPlaylistId: StateFlow<String?> = _selectedPlaylistId.asStateFlow()

  val ostDownloadStates: StateFlow<Map<String, OstDownloadState>> = ostLibraryManager.downloadStates
  val offlineOstRecords: StateFlow<List<OfflineOstRecord>> = ostLibraryManager.offlineRecords
  val ostPlaylists: StateFlow<List<OstPlaylist>> = ostLibraryManager.playlists

  private val sessionLoadedKhinsiderSections = mutableSetOf<String>()
  private val preferredFallbackSections = mutableSetOf<String>()

  val musicPlaybackState: StateFlow<MusicPlaybackUiState> = musicPlayer.playbackState

  private var simulatedPeriodIndex = 2
  private var lastObservedMinuteKey: String? = null
  private var lastCalendarDateKey: String? = null
  private var isForeground: Boolean = true
  private var darkHourAutoDismissJob: Job? = null
  private var dayTransitionAutoDismissJob: Job? = null

  private fun resolveEffectiveDate(base: Date, overrideHour: Int): Date {
    if (overrideHour !in 0..23) return base
    return Calendar.getInstance().apply {
      time = base
      set(Calendar.HOUR_OF_DAY, overrideHour)
      set(Calendar.MINUTE, 15)
    }.time
  }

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

  val statTasksRaw: StateFlow<List<StatTask>> = repository.observeStatTasks(currentUserId)
    .catch { error ->
      val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (firestoreError == null && error is CancellationException) throw error
      Log.w(TAG, "Error observing stat tasks", firestoreError ?: error)
      emit(emptyList())
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
      initialValue = emptyList()
    )

  val activeThemeTasks: StateFlow<List<StatTask>> = combine(
    themeMode,
    statTasksRaw
  ) { mode, tasks ->
    tasks.filter { it.themeKey == mode.key }
      .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
    initialValue = emptyList()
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
      BondSortOption.ARCANA -> filtered.sortedWith(
        compareBy<SocialLink> { link ->
          val idx = com.example.model.ARCANAS.indexOfFirst { it.name.equals(link.arcana, ignoreCase = true) }
          if (idx >= 0) idx else Int.MAX_VALUE
        }.thenBy { it.name.lowercase() }
      )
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

  init {
    refreshCalendarReminders()
    musicPlayer.onTrackResolvedListener = { resolved ->
      updateResolvedTrackInCatalog(resolved)
    }
    viewModelScope.launch {
      combine(
        _contractCeremony,
        _rankUpCelebration,
        _reverseCelebration,
        _brokenCelebration
      ) { ceremony, rankUp, reverse, broken ->
        ceremony != null || rankUp != null || reverse != null || broken != null
      }
        .distinctUntilChanged()
        .collect { sceneActive ->
          musicPlayer.setCeremonyPaused(sceneActive)
        }
    }
    viewModelScope.launch {
      while (isActive) {
        val rawNow = Date()
        val effectiveNow = resolveEffectiveDate(rawNow, _simulatedHourOverride.value)
        _currentClockDate.value = effectiveNow
        val dateKey = LunarClockHelper.dateKeyFor(rawNow)
        if (lastCalendarDateKey != null && lastCalendarDateKey != dateKey) {
          refreshCalendarReminders(rawNow)
        }
        lastCalendarDateKey = dateKey
        if (isForeground) {
          evaluateMidnightStrike(rawNow)
        }
        val millisIntoSec = System.currentTimeMillis() % 1000L
        delay((1000L - millisIntoSec).coerceIn(200L, 1000L))
      }
    }
  }

  fun selectTab(tab: MainTab) {
    if (tab != _selectedTab.value) {
      if (tab == MainTab.STATUS) {
        soundEngine.playUiHome()
      } else {
        soundEngine.playUiSwitch()
      }
      _selectedTab.value = tab
      if (tab == MainTab.MUSIC) {
        ensureOstSectionLoaded(_selectedMusicGame.value, _selectedMusicVersion.value)
      }
    }
  }

  fun updateSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun updateSortOption(option: BondSortOption) {
    if (option != _sortOption.value) {
      soundEngine.playUiSwitch()
    }
    _sortOption.value = option
  }

  fun openDetail(linkId: String) {
    soundEngine.playMenuOpen()
    _activeDetailId.value = linkId
  }

  fun switchDetail(linkId: String) {
    soundEngine.playUiSwitch()
    _activeDetailId.value = linkId
  }

  fun closeDetail() {
    soundEngine.playMenuClose()
    _activeDetailId.value = null
  }

  fun setTheme(mode: PersonaThemeMode) {
    soundEngine.playUiSwitch()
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
    soundEngine.playUiPress()
    viewModelScope.launch {
      repository.addSocialLink(currentUserId, cleanName, cleanRole, arcana, cleanRank, description)
        .onSuccess { newId ->
          val celebration = RankUpCelebration(
            linkId = newId,
            newRank = cleanRank,
            arcana = arcana,
            role = cleanRole,
            name = cleanName,
            isInitialCreation = true
          )
          if (cleanRank >= 10) {
            // Created directly at Rank 10: go straight to Rank 10 splash -> Max Rank 10 awakening
            soundEngine.startRankUp(10)
            _rankUpCelebration.value = celebration
          } else {
            val hasVoice = soundEngine.sfxEnabled &&
              (soundEngine.hasCustomContractAudio() ||
                soundEngine.resolveVoiceAsset(arcana, false, soundEngine.romanceRouteEnabled) != null)
            soundEngine.playContractAwakening(arcana = arcana, isMaxRank = false)
            _contractCeremony.value = ContractCeremonyState(
              arcana = arcana,
              mode = ContractCeremonyMode.NEW_BOND,
              hasVoice = hasVoice,
              followUpRankUp = celebration
            )
          }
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
    soundEngine.playUiPress()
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

  fun severBond(link: SocialLink) {
    soundEngine.playUiPress()
    viewModelScope.launch {
      repository.deleteSocialLink(currentUserId, link.id)
        .onSuccess {
          if (_activeDetailId.value == link.id) {
            _activeDetailId.value = null
          }
          soundEngine.startSeverBond()
          _brokenCelebration.value = BrokenBondCelebration(
            linkId = link.id,
            rank = link.rankInt,
            arcana = link.arcana,
            role = link.role.ifBlank { "Companion" },
            name = link.name
          )
        }
        .onFailure {
          soundEngine.playUiBack()
          showToast(it.localizedMessage ?: "Failed to sever bond")
        }
    }
  }

  fun dismissBrokenSplash() {
    if (_brokenCelebration.value == null) return
    _brokenCelebration.value = null
    soundEngine.stopSeverBond()
    soundEngine.playUiPress()
    showToast("BOND SEVERED")
  }

  fun triggerRankUp(link: SocialLink) {
    if (link.reversed) {
      soundEngine.playUiBack()
      showToast("BOND IS REVERSED — RECONCILE FIRST")
      return
    }
    if (link.rankInt >= 10) {
      soundEngine.playUiBack()
      showToast("MAX RANK REACHED")
      return
    }
    val nextRank = (link.rankInt + 1).coerceAtMost(10)
    soundEngine.playUiPress()
    viewModelScope.launch {
      repository.rankUpSocialLink(
        userId = currentUserId,
        linkId = link.id,
        newRank = nextRank,
        latestEventNote = link.latestEventNote
      ).onSuccess {
        soundEngine.startRankUp(nextRank)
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

  fun triggerReverseBond(link: SocialLink) {
    if (link.reversed) return
    soundEngine.playUiPress()
    viewModelScope.launch {
      repository.setSocialLinkReversed(
        userId = currentUserId,
        linkId = link.id,
        reversed = true,
        latestEventNote = link.latestEventNote
      ).onSuccess {
        soundEngine.startReverseBond()
        _reverseCelebration.value = ReverseCelebration(
          linkId = link.id,
          rank = link.rankInt,
          arcana = link.arcana,
          name = link.name
        )
      }.onFailure {
        showToast(it.localizedMessage ?: "Failed to reverse bond")
      }
    }
  }

  fun dismissReverseSplash() {
    if (_reverseCelebration.value == null) return
    _reverseCelebration.value = null
    soundEngine.stopReverseBond()
    soundEngine.playUiPress()
  }

  fun triggerReconcileBond(link: SocialLink) {
    if (!link.reversed) return
    soundEngine.playUiPress()
    viewModelScope.launch {
      repository.setSocialLinkReversed(
        userId = currentUserId,
        linkId = link.id,
        reversed = false,
        latestEventNote = link.latestEventNote
      ).onSuccess {
        soundEngine.playReconcileBond()
        showToast("BOND RECONCILED")
      }.onFailure {
        showToast(it.localizedMessage ?: "Failed to reconcile bond")
      }
    }
  }

  fun dismissRankUpSplash() {
    val celebration = _rankUpCelebration.value ?: return
    _rankUpCelebration.value = null
    if (celebration.isPreviewOnly) {
      soundEngine.stopRankUp(enteringMaxCeremony = false)
      soundEngine.playUiPress()
      return
    }
    val enteringMax = celebration.newRank >= 10
    soundEngine.stopRankUp(enteringMaxCeremony = enteringMax)
    soundEngine.playUiPress()
    if (enteringMax) {
      // Rank 10 Maxed Awakening hits only after hitting rank 10!
      val hasVoice = soundEngine.sfxEnabled &&
        soundEngine.resolveVoiceAsset(celebration.arcana, true, soundEngine.romanceRouteEnabled) != null
      soundEngine.playContractAwakening(
        arcana = celebration.arcana,
        isMaxRank = true
      )
      _contractCeremony.value = ContractCeremonyState(
        arcana = celebration.arcana,
        mode = ContractCeremonyMode.MAX_RANK_10,
        hasVoice = hasVoice,
        pendingMemoryAfter = if (celebration.isInitialCreation) null else celebration
      )
    } else if (!celebration.isInitialCreation) {
      soundEngine.playMenuOpen()
      _eventMemoryTarget.value = celebration
    }
  }

  fun submitEventMemory(note: String) {
    val target = _eventMemoryTarget.value
    _eventMemoryTarget.value = null
    soundEngine.playUiPress()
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
    soundEngine.playUiBack()
    _eventMemoryTarget.value = null
  }

  fun trainStat(definition: StatDefinition, currentStat: SocialStat?, pointsDelta: Int = 1) {
    val mode = themeMode.value
    val currentRank = (currentStat?.rankInt ?: 1).coerceIn(1, definition.maxRank)
    if (currentRank >= definition.maxRank) return

    val (nextRank, nextPoints, leveledUp) = computeStatProgression(
      definition = definition,
      currentStat = currentStat,
      pointsDelta = pointsDelta
    )

    pulseCounter += 1L
    _lastStatPulse.value = StatPulseEffect(
      token = pulseCounter,
      statNames = setOf(definition.name),
      pointsAdded = pointsDelta.coerceIn(1, 10),
      leveledUp = leveledUp
    )

    soundEngine.playStatTrain(
      leveledUp = leveledUp,
      isNowMax = leveledUp && nextRank >= definition.maxRank
    )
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

  fun createStatTask(
    title: String,
    statNames: List<String>,
    pointsPerCompletion: Int,
    repeatable: Boolean
  ) {
    val mode = themeMode.value
    soundEngine.playUiPress()
    viewModelScope.launch {
      repository.addStatTask(
        userId = currentUserId,
        theme = mode,
        title = title,
        statNames = statNames,
        pointsPerCompletion = pointsPerCompletion,
        repeatable = repeatable
      ).onSuccess {
        showToast("TASK REGISTERED")
      }.onFailure {
        showToast(it.localizedMessage ?: "Failed to create stat task")
      }
    }
  }

  fun completeStatTask(task: StatTask) {
    val mode = themeMode.value
    val defs = SocialStatsCatalog.definitionsFor(mode)
    val currentStats = activeThemeStats.value
    val points = task.pointsInt
    val targets = defs.filter { it.name in task.statNames }
    if (targets.isEmpty()) return

    var anyLeveledUp = false
    var anyMaxed = false
    var anyAdded = false
    val leveledNames = mutableListOf<String>()
    val boostedNames = mutableSetOf<String>()

    val updates = targets.mapNotNull { def ->
      val existing = currentStats[def.name]
      val currentRank = (existing?.rankInt ?: 1).coerceIn(1, def.maxRank)
      if (currentRank >= def.maxRank) {
        null
      } else {
        anyAdded = true
        boostedNames.add(def.name)
        val (nextRank, nextPoints, leveledUp) = computeStatProgression(def, existing, points)
        if (leveledUp) {
          anyLeveledUp = true
          leveledNames.add(def.name.uppercase())
          if (nextRank >= def.maxRank) anyMaxed = true
        }
        Triple(def.name, nextRank, nextPoints)
      }
    }

    if (boostedNames.isEmpty()) {
      // Still pulse the targeted stats visually even if already maxed
      boostedNames.addAll(targets.map { it.name })
    }

    pulseCounter += 1L
    _lastStatPulse.value = StatPulseEffect(
      token = pulseCounter,
      statNames = boostedNames,
      pointsAdded = points,
      leveledUp = anyLeveledUp
    )

    if (anyAdded) {
      soundEngine.playStatTrain(leveledUp = anyLeveledUp, isNowMax = anyMaxed)
    } else {
      soundEngine.playUiPress()
    }

    when {
      leveledNames.isNotEmpty() -> showToast("${leveledNames.joinToString(" & ")} LEVEL UP!")
      !task.repeatable -> showToast("ONE-OFF COMPLETED (+$points)")
      anyAdded -> showToast("${task.title.uppercase()} (+$points)")
      else -> showToast("STATS ALREADY MAXED")
    }

    viewModelScope.launch {
      updates.forEach { (statName, nextRank, nextPoints) ->
        repository.upsertSocialStat(
          userId = currentUserId,
          theme = mode,
          statName = statName,
          rank = nextRank,
          points = nextPoints
        )
      }
      if (task.repeatable) {
        repository.incrementStatTaskCompletion(
          userId = currentUserId,
          taskId = task.id,
          nextCount = (task.completionCount + 1L).coerceAtMost(100000L)
        )
      } else {
        repository.deleteStatTask(currentUserId, task.id)
      }
    }
  }

  fun deleteStatTask(taskId: String) {
    soundEngine.playUiBack()
    viewModelScope.launch {
      repository.deleteStatTask(currentUserId, taskId)
        .onFailure {
          showToast(it.localizedMessage ?: "Failed to delete task")
        }
    }
  }

  private fun computeStatProgression(
    definition: StatDefinition,
    currentStat: SocialStat?,
    pointsDelta: Int
  ): Triple<Int, Int, Boolean> {
    val currentRank = (currentStat?.rankInt ?: 1).coerceIn(1, definition.maxRank)
    if (currentRank >= definition.maxRank) return Triple(definition.maxRank, 0, false)

    var nextPoints = (currentStat?.pointsInt ?: 0).coerceAtLeast(0) + pointsDelta.coerceIn(1, 10)
    var nextRank = currentRank
    var leveledUp = false

    while (nextRank < definition.maxRank) {
      val needed = definition.pointsNeededForRank(nextRank)
      if (nextPoints >= needed) {
        nextPoints -= needed
        nextRank = (nextRank + 1).coerceAtMost(definition.maxRank)
        leveledUp = true
      } else {
        break
      }
    }
    if (nextRank >= definition.maxRank) {
      nextRank = definition.maxRank
      nextPoints = 0
    }
    return Triple(nextRank, nextPoints, leveledUp)
  }

  fun playContractVow(arcana: String, isMaxRank: Boolean = false) {
    val hasVoice = soundEngine.sfxEnabled &&
      ((!isMaxRank && soundEngine.hasCustomContractAudio()) ||
        soundEngine.resolveVoiceAsset(arcana, isMaxRank, soundEngine.romanceRouteEnabled) != null)
    soundEngine.playUiPress()
    soundEngine.playContractAwakening(arcana = arcana, isMaxRank = isMaxRank)
    _contractCeremony.value = ContractCeremonyState(
      arcana = arcana,
      mode = if (isMaxRank) ContractCeremonyMode.MAX_RANK_10 else ContractCeremonyMode.NEW_BOND,
      hasVoice = hasVoice
    )
  }

  fun dismissContractScene() {
    val current = _contractCeremony.value ?: return
    _contractCeremony.value = null
    soundEngine.stopContractAudio()
    soundEngine.playUiPress()

    if (current.followUpRankUp != null) {
      soundEngine.startRankUp(current.followUpRankUp.newRank)
      _rankUpCelebration.value = current.followUpRankUp
    } else if (current.pendingMemoryAfter != null) {
      soundEngine.playMenuOpen()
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

  fun setSfxEnabled(enabled: Boolean) {
    soundEngine.setSfxEnabled(enabled)
    _sfxEnabled.value = enabled
    if (enabled) soundEngine.playUiSwitch()
  }

  fun setBgmEnabled(enabled: Boolean) {
    soundEngine.playUiSwitch()
    soundEngine.setBgmEnabled(enabled)
    _bgmEnabled.value = enabled
  }

  fun setRomanceRouteEnabled(enabled: Boolean) {
    soundEngine.playUiSwitch()
    soundEngine.setRomanceRouteEnabled(enabled)
    _romanceRouteEnabled.value = enabled
  }

  fun setAllowDuplicateArcana(enabled: Boolean) {
    soundEngine.playUiSwitch()
    appPreferences.allowDuplicateArcana = enabled
    _allowDuplicateArcana.value = enabled
    showToast(if (enabled) "DUPLICATE ARCANA ON (RESTRICTION OFF)" else "TRUE PERSONA EXPERIENCE (RESTRICTIVE)")
  }

  fun setAfterSchoolStartMinutes(totalMinutes: Int) {
    val clamped = totalMinutes.coerceIn(
      AppPreferences.MIN_AFTER_SCHOOL_START_MIN,
      AppPreferences.MAX_AFTER_SCHOOL_START_MIN
    )
    soundEngine.playUiSwitch()
    appPreferences.afterSchoolStartMinutes = clamped
    _afterSchoolStartMinutes.value = clamped
    showToast("AFTER SCHOOL SET TO ${LunarClockHelper.formatMinutesAsClock(clamped)}")
  }

  fun setDeveloperSettingsEnabled(enabled: Boolean) {
    soundEngine.playUiSwitch()
    appPreferences.developerSettingsEnabled = enabled
    _developerSettingsEnabled.value = enabled
    if (!enabled) {
      if (_simulatedHourOverride.value >= 0) {
        appPreferences.simulatedHourOverride = -1
        _simulatedHourOverride.value = -1
        _currentClockDate.value = Date()
      }
      if (_p4WeatherOverride.value != P4WeatherCondition.AUTO) {
        appPreferences.p4WeatherOverrideKey = P4WeatherCondition.AUTO.key
        _p4WeatherOverride.value = P4WeatherCondition.AUTO
      }
      if (_crtScanlinesEnabled.value) {
        appPreferences.crtScanlinesEnabled = false
        _crtScanlinesEnabled.value = false
      }
    }
    showToast(if (enabled) "DEVELOPER SETTINGS UNLOCKED" else "DEVELOPER SETTINGS HIDDEN")
  }

  fun setSimulatedHourOverride(hour24: Int) {
    val clamped = hour24.coerceIn(-1, 23)
    soundEngine.playUiSwitch()
    appPreferences.simulatedHourOverride = clamped
    _simulatedHourOverride.value = clamped
    val effective = resolveEffectiveDate(Date(), clamped)
    _currentClockDate.value = effective
    val periodTitle = LunarClockHelper.currentPeriodAndClock(effective, _afterSchoolStartMinutes.value)
      .first
      .titleFor(themeMode.value)
    showToast(if (clamped < 0) "LIVE SYSTEM CLOCK RESTORED" else "SIMULATED: ${periodTitle.uppercase()}")
  }

  fun setForceDayTransitionOnResume(enabled: Boolean) {
    soundEngine.playUiSwitch()
    appPreferences.forceDayTransitionOnResume = enabled
    _forceDayTransitionOnResume.value = enabled
  }

  fun setP4WeatherOverride(condition: P4WeatherCondition) {
    soundEngine.playUiSwitch()
    appPreferences.p4WeatherOverrideKey = condition.key
    _p4WeatherOverride.value = condition
    showToast(
      if (condition == P4WeatherCondition.AUTO) "WEATHER: AUTO FORECAST"
      else "WEATHER PREVIEW: ${condition.chipLabel.uppercase()}"
    )
  }

  fun setCrtScanlinesEnabled(enabled: Boolean) {
    soundEngine.playUiSwitch()
    appPreferences.crtScanlinesEnabled = enabled
    _crtScanlinesEnabled.value = enabled
    showToast(if (enabled) "RETRO CRT SCANLINES ON" else "RETRO CRT SCANLINES OFF")
  }

  fun triggerMidnightTvBroadcast() {
    val broadcasts = listOf(
      MidnightTvBlurb(
        channelTag = "CH 00 // MIDNIGHT",
        showTitle = "JUNES LATE-NIGHT SPECIAL",
        forecastLine = "Everyday's great at your Junes — even past 12:00 AM.",
        moodNote = "Bonus vibe: Treat yourself to an After School hangout tomorrow!"
      ),
      MidnightTvBlurb(
        channelTag = "CH 04 // INABA WEATHER",
        showTitle = "MAYUMI'S RAINY FORECAST",
        forecastLine = "Heavy yellow fog drifting across the shopping district tonight.",
        moodNote = "Indoor Tip: Great weather for catching up on Social Qualities."
      ),
      MidnightTvBlurb(
        channelTag = "CH 07 // VELVET SHOPPING",
        showTitle = "TANAKA'S SECRET BROADCAST",
        forecastLine = "Limited-edition Arcana charisma boost — available only to night owls!",
        moodNote = "Side Effect: May cause spontaneous note bursts."
      ),
      MidnightTvBlurb(
        channelTag = "CH 11 // BEAR-Y NEWS",
        showTitle = "TEDDIE'S MIDNIGHT REPORT",
        forecastLine = "Un-bear-lievable bond energy detected near Yasogai High!",
        moodNote = "Tip: Check in on any quiet Social Links soon."
      ),
      MidnightTvBlurb(
        channelTag = "CH 99 // STATIC SIGNAL",
        showTitle = "SHADOW SIGNAL TEST CARD",
        forecastLine = "Color bars aligned. Sync pulse steady across P3, P4 & P5 modes.",
        moodNote = "System Check: All broadcast channels nominal."
      )
    )
    val picked = broadcasts.random()
    soundEngine.playSlashTransition()
    _midnightTvBlurb.value = picked
  }

  fun dismissMidnightTvBroadcast() {
    _midnightTvBlurb.value = null
    soundEngine.playUiBack()
  }

  fun resetDeveloperOverrides() {
    soundEngine.playUiPress()
    appPreferences.simulatedHourOverride = -1
    _simulatedHourOverride.value = -1
    _currentClockDate.value = Date()
    appPreferences.p4WeatherOverrideKey = P4WeatherCondition.AUTO.key
    _p4WeatherOverride.value = P4WeatherCondition.AUTO
    appPreferences.crtScanlinesEnabled = false
    _crtScanlinesEnabled.value = false
    appPreferences.forceDayTransitionOnResume = false
    _forceDayTransitionOnResume.value = false
    showToast("DEV OVERRIDES RESET")
  }

  fun resetDailyOverlayLocks() {
    soundEngine.playUiPress()
    appPreferences.lastDayTransitionDateKey = null
    appPreferences.lastMidnightOverlayDateKey = null
    showToast("DAILY OVERLAY LOCKS RESET")
  }

  fun triggerStatPulsePreview() {
    val defs = SocialStatsCatalog.definitionsFor(themeMode.value)
    val firstStat = defs.firstOrNull()?.name ?: return
    pulseCounter += 1L
    _lastStatPulse.value = StatPulseEffect(
      token = pulseCounter,
      statNames = setOf(firstStat),
      pointsAdded = 3,
      leveledUp = true
    )
    soundEngine.playStatTrain(leveledUp = true, isNowMax = false)
    showToast("STAT PULSE PREVIEW (+3)")
  }

  fun previewRankUpSplash(rank: Int = 9) {
    val cleanRank = rank.coerceIn(2, 10)
    soundEngine.startRankUp(cleanRank)
    _rankUpCelebration.value = RankUpCelebration(
      linkId = "preview",
      newRank = cleanRank,
      arcana = "Fool",
      role = "Velvet Visitor",
      name = "Protagonist",
      isInitialCreation = false,
      isPreviewOnly = true
    )
  }

  fun drawVelvetFortune() {
    val catalogEntries = com.example.model.ArcanaCompendiumCatalog.entries
    val picked = catalogEntries.random()
    val stats = SocialStatsCatalog.definitionsFor(themeMode.value).map { it.name }
    val luckyStat = stats.randomOrNull() ?: "Charm"
    val themePhrase = picked.themes.take(2).joinToString(" & ").lowercase()
    val fortuneText = when (picked.arcanaKey) {
      "Fool" -> "Every detour opens a new door today. Trust your curiosity and follow an unexpected invitation."
      "Magician" -> "Spark turns into craft when you take the first step—stop doubting and start creating."
      "Priestess" -> "Quiet intuition cuts through the noise. Listen carefully before speaking your mind."
      "Empress" -> "Warmth shared freely returns twofold. Make time for both someone dear and yourself."
      "Emperor" -> "Steady resolve sets the pace for everyone around you. Own the call you know is right."
      "Lovers" -> "Sincere honesty deepens the bond closest to you. Choose what genuinely resonates."
      "Star" -> "Even a distant goal burns brighter tonight. Keep your eyes fixed on what inspires you."
      "Sun" -> "Unfiltered optimism clears heavy clouds—step out and bring someone along for the ride."
      else -> "Today leans toward $themePhrase. Lean into your $luckyStat and an ordinary moment will turn memorable."
    }
    soundEngine.playSfx(com.example.audio.SfxId.CARD, 0.9f)
    _velvetFortune.value = VelvetFortuneResult(
      arcanaKey = picked.arcanaKey,
      displayTitle = picked.displayTitle,
      fortuneText = fortuneText,
      luckyStat = luckyStat
    )
  }

  fun dismissVelvetFortune() {
    _velvetFortune.value = null
    soundEngine.playUiBack()
  }

  fun playNoteShowerSfx() {
    soundEngine.playStatTrain(leveledUp = true, isNowMax = true)
    showToast("NOTE BURST SHOWER ♪♫♬")
  }

  fun openCalendarModal() {
    soundEngine.playMenuOpen()
    _calendarModalVisible.value = true
  }

  fun closeCalendarModal() {
    soundEngine.playMenuClose()
    _calendarModalVisible.value = false
  }

  fun triggerDarkHourStrike(isPreview: Boolean = false) {
    if (_darkHourStrikeActive.value) return
    _dayTransitionTarget.value = null
    _calendarModalVisible.value = false
    _darkHourStrikeActive.value = true
    soundEngine.playSlashTransition()
    darkHourAutoDismissJob?.cancel()
    darkHourAutoDismissJob = viewModelScope.launch {
      delay(950L)
      soundEngine.playSfx(com.example.audio.SfxId.CARD, 0.95f)
      delay(2450L)
      _darkHourStrikeActive.value = false
    }
    if (isPreview) {
      showToast(
        if (themeMode.value == PersonaThemeMode.P3) "MIDNIGHT DARK HOUR SEQUENCE"
        else "MIDNIGHT CHANNEL BROADCAST"
      )
    }
  }

  fun dismissDarkHourStrike() {
    if (!_darkHourStrikeActive.value) return
    darkHourAutoDismissJob?.cancel()
    _darkHourStrikeActive.value = false
    soundEngine.playUiPress()
  }

  fun triggerDayTransition(date: Date = Date()) {
    if (_darkHourStrikeActive.value) return
    _calendarModalVisible.value = false
    _dayTransitionTarget.value = date
    soundEngine.playMenuOpen()
    dayTransitionAutoDismissJob?.cancel()
    dayTransitionAutoDismissJob = viewModelScope.launch {
      delay(3300L)
      if (_dayTransitionTarget.value == date) {
        _dayTransitionTarget.value = null
      }
    }
  }

  fun dismissDayTransition() {
    if (_dayTransitionTarget.value == null) return
    dayTransitionAutoDismissJob?.cancel()
    _dayTransitionTarget.value = null
    soundEngine.playUiPress()
  }

  private fun evaluateMidnightStrike(now: Date) {
    // Dark Hour 00:00 strike belongs strictly to Persona 3 mode
    if (themeMode.value != PersonaThemeMode.P3) return

    val cal = Calendar.getInstance().apply { time = now }
    val hour24 = cal.get(Calendar.HOUR_OF_DAY)
    val minute = cal.get(Calendar.MINUTE)
    val second = cal.get(Calendar.SECOND)
    val todayKey = LunarClockHelper.dateKeyFor(now)
    val minuteKey = "$todayKey-${hour24.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"

    val prevMinuteKey = lastObservedMinuteKey
    lastObservedMinuteKey = minuteKey

    val justCrossedMidnight = prevMinuteKey != null &&
      prevMinuteKey.endsWith("-23:59") &&
      hour24 == 0 && minute == 0

    val exactMidnightWindow = hour24 == 0 && minute == 0 && second <= 5

    if ((justCrossedMidnight || exactMidnightWindow) && appPreferences.lastMidnightOverlayDateKey != todayKey) {
      appPreferences.lastMidnightOverlayDateKey = todayKey
      triggerDarkHourStrike(isPreview = false)
    }
  }

  private fun evaluateAfterOneAmDayTransition(now: Date) {
    val cal = Calendar.getInstance().apply { time = now }
    val hour24 = cal.get(Calendar.HOUR_OF_DAY)
    val todayKey = LunarClockHelper.dateKeyFor(now)
    val forcedByDev = _developerSettingsEnabled.value && _forceDayTransitionOnResume.value
    // Only play after the user opens the app after 1:00 AM that day (outside Dark Hour)
    if ((forcedByDev || (hour24 >= 1 && appPreferences.lastDayTransitionDateKey != todayKey)) && !_darkHourStrikeActive.value) {
      appPreferences.lastDayTransitionDateKey = todayKey
      triggerDayTransition(now)
    }
  }

  fun refreshCalendarReminders(now: Date = Date()) {
    viewModelScope.launch {
      val custom = CalendarCountdownHelper.parseCustomDeadlines(appPreferences.customDeadlinesJson)
      val snap = withContext(Dispatchers.IO) {
        calendarEventsRepository.loadSnapshot(custom, now)
      }
      _calendarSnapshot.value = snap
    }
  }

  fun addCustomDeadline(
    title: String,
    year: Int,
    monthZeroBased: Int,
    day: Int,
    note: String = ""
  ) {
    val cleanTitle = title.trim()
    if (cleanTitle.isEmpty()) return
    val current = CalendarCountdownHelper.parseCustomDeadlines(appPreferences.customDeadlinesJson).toMutableList()
    current.add(calendarEventsRepository.createCustomDeadline(cleanTitle, year, monthZeroBased, day, note))
    appPreferences.customDeadlinesJson = CalendarCountdownHelper.serializeCustomDeadlines(current)
    soundEngine.playUiPress()
    refreshCalendarReminders()
    showToast("TARGET DEADLINE ADDED")
  }

  fun removeCustomDeadline(reminderId: String) {
    val rawId = reminderId.removePrefix("custom_")
    val current = CalendarCountdownHelper.parseCustomDeadlines(appPreferences.customDeadlinesJson)
    val filtered = current.filterNot { it.id == rawId }
    if (filtered.size != current.size) {
      appPreferences.customDeadlinesJson = CalendarCountdownHelper.serializeCustomDeadlines(filtered)
      soundEngine.playUiSwitch()
      refreshCalendarReminders()
      showToast("TARGET REMOVED")
    }
  }

  fun setAppForeground(foreground: Boolean) {
    isForeground = foreground
    soundEngine.setAppForeground(foreground)
    musicPlayer.setAppForeground(foreground)
    if (foreground) {
      val now = Date()
      _currentClockDate.value = resolveEffectiveDate(now, _simulatedHourOverride.value)
      evaluateMidnightStrike(now)
      evaluateAfterOneAmDayTransition(now)
      refreshCalendarReminders(now)
    }
  }

  fun playUiPress() = soundEngine.playUiPress()
  fun playUiBack() = soundEngine.playUiBack()
  fun playMenuOpen() = soundEngine.playMenuOpen()
  fun playMenuClose() = soundEngine.playMenuClose()
  fun playUiSwitch() = soundEngine.playUiSwitch()

  fun saveCustomAudio(uri: Uri) {
    viewModelScope.launch {
      val saved = soundEngine.saveCustomContractAudio(uri)
      _hasCustomAudio.value = saved
      if (saved) {
        soundEngine.playUiPress()
        showToast("CONTRACT AUDIO SAVED!")
      } else {
        soundEngine.playUiBack()
        showToast("COULD NOT LOAD AUDIO FILE")
      }
    }
  }

  fun clearCustomAudio() {
    soundEngine.playUiSwitch()
    soundEngine.clearCustomContractAudio()
    _hasCustomAudio.value = false
    showToast("REVERTED TO BUNDLED VOICE")
  }

  fun previewContractAudio() {
    playContractVow(arcana = "Fool", isMaxRank = false)
  }

  fun buildBackupJson(): String {
    val links = (socialLinksState.value as? UiState.Success)?.data ?: emptyList()
    return repository.buildBackupJson(themeMode.value, links, socialStatsRaw.value, statTasksRaw.value)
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
    _rankUpCelebration.value = null
    _reverseCelebration.value = null
    _brokenCelebration.value = null
    _contractCeremony.value = null
    _eventMemoryTarget.value = null
    soundEngine.stopReverseBond()
    soundEngine.stopSeverBond()
    soundEngine.stopContractAudio()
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

  private fun updateResolvedTrackInCatalog(resolved: OstTrack) {
    val sectionKey = OstSectionKey(resolved.game, resolved.version).storageKey
    _ostCatalogBySection.update { map ->
      val list = map[sectionKey] ?: return@update map
      if (list.none { it.id == resolved.id }) return@update map
      map + (sectionKey to list.map { if (it.id == resolved.id) resolved else it })
    }
  }

  fun selectMusicGame(game: PersonaThemeMode) {
    if (_selectedMusicGame.value != game) {
      soundEngine.playUiSwitch()
      _selectedMusicGame.value = game
      _ostRemoteSearchResults.value = emptyList()
      ensureOstSectionLoaded(game, _selectedMusicVersion.value)
    }
  }

  fun selectMusicVersion(version: OstVersionTier) {
    if (_selectedMusicVersion.value != version) {
      soundEngine.playUiSwitch()
      _selectedMusicVersion.value = version
      _ostRemoteSearchResults.value = emptyList()
      ensureOstSectionLoaded(_selectedMusicGame.value, version)
    }
  }

  fun updateMusicSearchQuery(query: String) {
    _musicSearchQuery.value = query
    if (query.isBlank()) {
      _ostRemoteSearchResults.value = emptyList()
    }
  }

  fun toggleCustomTracksOnly() {
    soundEngine.playUiSwitch()
    val next = !_showCustomTracksOnly.value
    _showCustomTracksOnly.value = next
    _musicLibrarySection.value = if (next) OstLibrarySection.MY_TRACKS else OstLibrarySection.ALL_OST
  }

  fun selectMusicLibrarySection(section: OstLibrarySection) {
    if (_musicLibrarySection.value != section) {
      soundEngine.playUiSwitch()
      _musicLibrarySection.value = section
      _showCustomTracksOnly.value = (section == OstLibrarySection.MY_TRACKS)
      if (section != OstLibrarySection.PLAYLISTS) {
        _selectedPlaylistId.value = null
      }
    }
  }

  fun openPlaylist(playlistId: String) {
    soundEngine.playMenuOpen()
    _musicLibrarySection.value = OstLibrarySection.PLAYLISTS
    _selectedPlaylistId.value = playlistId
  }

  fun closePlaylist() {
    soundEngine.playMenuClose()
    _selectedPlaylistId.value = null
  }

  fun setBackgroundAudioEnabled(enabled: Boolean) {
    soundEngine.playUiSwitch()
    appPreferences.backgroundAudioEnabled = enabled
    _backgroundAudioEnabled.value = enabled
    musicPlayer.setBackgroundAudioEnabled(enabled)
    showToast(if (enabled) "BACKGROUND AUDIO ON" else "BACKGROUND AUDIO OFF")
  }

  fun ensureOstSectionLoaded(
    game: PersonaThemeMode = _selectedMusicGame.value,
    version: OstVersionTier = _selectedMusicVersion.value,
    forceRefresh: Boolean = false
  ) {
    val section = OstSectionKey(game, version)
    val key = section.storageKey
    val currentState = _ostLoadStateBySection.value[key]
    val existing = _ostCatalogBySection.value[key].orEmpty()
    if (currentState is OstSectionLoadState.Loading) return

    if (forceRefresh) {
      preferredFallbackSections.remove(key)
    }

    val useItunesOnly = key in preferredFallbackSections
    val alreadyFreshKhinsider = !forceRefresh &&
      key in sessionLoadedKhinsiderSections &&
      existing.any { it.sourceType == OstSourceType.KHINSIDER }
    val alreadyFreshItunes = !forceRefresh &&
      useItunesOnly &&
      currentState is OstSectionLoadState.Ready &&
      !currentState.fromCache &&
      existing.isNotEmpty()

    if (alreadyFreshKhinsider || alreadyFreshItunes) return

    _ostLoadStateBySection.update { it + (key to OstSectionLoadState.Loading) }
    viewModelScope.launch {
      if (!useItunesOnly) {
        val khResult = ostCatalogRepository.fetchKhinsiderSection(
          section = section,
          preferredAlbum = _khinsiderActiveAlbumBySection.value[key]
        )
        khResult.onSuccess { outcome ->
          sessionLoadedKhinsiderSections.add(key)
          _ostCatalogBySection.update { it + (key to outcome.tracks) }
          _khinsiderActiveAlbumBySection.update { it + (key to outcome.activeAlbum) }
          _khinsiderAlbumVariantsBySection.update { it + (key to outcome.albumVariants) }
          _ostLoadStateBySection.update {
            it + (key to OstSectionLoadState.Ready(
              fromCache = false,
              sourceType = OstSourceType.KHINSIDER
            ))
          }
          if (forceRefresh) {
            showToast("${outcome.activeAlbum.title.uppercase()} (${outcome.tracks.size} FULL TRACKS)")
          }
          return@launch
        }

        val khError = khResult.exceptionOrNull()
        val hasCachedKhinsider = existing.any { it.sourceType == OstSourceType.KHINSIDER }
        if (hasCachedKhinsider) {
          _ostLoadStateBySection.update {
            it + (key to OstSectionLoadState.Ready(
              fromCache = true,
              sourceType = OstSourceType.KHINSIDER,
              fallbackNote = "Using cached KHInsider tracklist (${khError?.localizedMessage ?: "offline"})."
            ))
          }
          if (forceRefresh) {
            showToast("OFFLINE — USING CACHED KHINSIDER OST")
          }
          return@launch
        }
      }

      // Automatic fallback to 30-second iTunes previews
      ostCatalogRepository.fetchSectionTracks(section)
        .onSuccess { fetched ->
          if (fetched.isNotEmpty()) {
            _ostCatalogBySection.update { it + (key to fetched) }
            _ostLoadStateBySection.update {
              it + (key to OstSectionLoadState.Ready(
                fromCache = false,
                sourceType = OstSourceType.ITUNES_PREVIEW,
                fallbackNote = if (useItunesOnly) {
                  "Showing 30s iTunes preview catalog."
                } else {
                  "KHInsider temporarily unreachable — fell back to 30s previews."
                }
              ))
            }
          } else if (existing.isNotEmpty()) {
            val cachedType = existing.firstOrNull()?.sourceType ?: OstSourceType.ITUNES_PREVIEW
            _ostLoadStateBySection.update {
              it + (key to OstSectionLoadState.Ready(fromCache = true, sourceType = cachedType))
            }
          } else {
            _ostLoadStateBySection.update {
              it + (key to OstSectionLoadState.Error("Unable to load OST tracks from KHInsider or preview API."))
            }
          }
        }
        .onFailure { err ->
          if (existing.isNotEmpty()) {
            val cachedType = existing.firstOrNull()?.sourceType ?: OstSourceType.ITUNES_PREVIEW
            _ostLoadStateBySection.update {
              it + (key to OstSectionLoadState.Ready(fromCache = true, sourceType = cachedType))
            }
            if (forceRefresh) {
              showToast("OFFLINE — USING CACHED TRACKLIST")
            }
          } else {
            _ostLoadStateBySection.update {
              it + (key to OstSectionLoadState.Error(err.localizedMessage ?: "Unable to reach KHInsider or OST preview API."))
            }
          }
        }
    }
  }

  fun selectKhinsiderAlbumVariant(album: OstAlbumSummary) {
    val section = OstSectionKey(_selectedMusicGame.value, _selectedMusicVersion.value)
    val key = section.storageKey
    soundEngine.playUiPress()
    preferredFallbackSections.remove(key)
    _ostLoadStateBySection.update { it + (key to OstSectionLoadState.Loading) }
    viewModelScope.launch {
      ostCatalogRepository.fetchKhinsiderAlbumForSection(album, section)
        .onSuccess { outcome ->
          sessionLoadedKhinsiderSections.add(key)
          _ostCatalogBySection.update { it + (key to outcome.tracks) }
          _khinsiderActiveAlbumBySection.update { it + (key to outcome.activeAlbum) }
          _khinsiderAlbumVariantsBySection.update { current ->
            val merged = (listOf(outcome.activeAlbum) + current[key].orEmpty())
              .distinctBy { it.slug }
            current + (key to merged)
          }
          _ostLoadStateBySection.update {
            it + (key to OstSectionLoadState.Ready(fromCache = false, sourceType = OstSourceType.KHINSIDER))
          }
          showToast("LOADED ${outcome.activeAlbum.title.uppercase()} (${outcome.tracks.size})")
        }
        .onFailure { err ->
          val existing = _ostCatalogBySection.value[key].orEmpty()
          if (existing.isNotEmpty()) {
            val cachedType = existing.firstOrNull()?.sourceType ?: OstSourceType.KHINSIDER
            _ostLoadStateBySection.update {
              it + (key to OstSectionLoadState.Ready(fromCache = true, sourceType = cachedType))
            }
          } else {
            _ostLoadStateBySection.update {
              it + (key to OstSectionLoadState.Error(err.localizedMessage ?: "Could not load selected album."))
            }
          }
          showToast("FAILED TO LOAD ALBUM")
        }
    }
  }

  fun searchKhinsiderAlbums(query: String) {
    val clean = query.trim()
    if (clean.isBlank()) {
      _khinsiderAlbumSearchResults.value = emptyList()
      return
    }
    soundEngine.playUiPress()
    _isSearchingKhinsiderAlbums.value = true
    viewModelScope.launch {
      ostCatalogRepository.searchKhinsiderAlbums(clean)
        .onSuccess { albums ->
          _khinsiderAlbumSearchResults.value = albums
          _isSearchingKhinsiderAlbums.value = false
          if (albums.isEmpty()) {
            showToast("NO KHINSIDER ALBUMS FOR \"$clean\"")
          }
        }
        .onFailure { err ->
          _isSearchingKhinsiderAlbums.value = false
          showToast(err.localizedMessage ?: "KHINSIDER SEARCH UNAVAILABLE")
        }
    }
  }

  fun switchSectionToItunesFallback() {
    val section = OstSectionKey(_selectedMusicGame.value, _selectedMusicVersion.value)
    val key = section.storageKey
    soundEngine.playUiSwitch()
    preferredFallbackSections.add(key)
    _ostLoadStateBySection.update { it + (key to OstSectionLoadState.Loading) }
    viewModelScope.launch {
      ostCatalogRepository.fetchSectionTracks(section)
        .onSuccess { tracks ->
          if (tracks.isNotEmpty()) {
            _ostCatalogBySection.update { it + (key to tracks) }
            _ostLoadStateBySection.update {
              it + (key to OstSectionLoadState.Ready(
                fromCache = false,
                sourceType = OstSourceType.ITUNES_PREVIEW,
                fallbackNote = "Showing 30s iTunes preview fallback. Tap Retry KHInsider anytime."
              ))
            }
            showToast("SWITCHED TO 30S PREVIEW FALLBACK")
          } else {
            _ostLoadStateBySection.update {
              it + (key to OstSectionLoadState.Error("No 30s previews returned."))
            }
          }
        }
        .onFailure { err ->
          _ostLoadStateBySection.update {
            it + (key to OstSectionLoadState.Error(err.localizedMessage ?: "Preview API unavailable."))
          }
        }
    }
  }

  fun retryKhinsiderSection() {
    val key = OstSectionKey(_selectedMusicGame.value, _selectedMusicVersion.value).storageKey
    preferredFallbackSections.remove(key)
    sessionLoadedKhinsiderSections.remove(key)
    ensureOstSectionLoaded(_selectedMusicGame.value, _selectedMusicVersion.value, forceRefresh = true)
  }

  fun searchOstRemote(query: String = _musicSearchQuery.value) {
    val clean = query.trim()
    if (clean.isBlank()) {
      _ostRemoteSearchResults.value = emptyList()
      return
    }
    val section = OstSectionKey(_selectedMusicGame.value, _selectedMusicVersion.value)
    soundEngine.playUiPress()
    _ostRemoteSearching.value = true
    viewModelScope.launch {
      ostCatalogRepository.searchRemoteTracks(clean, section)
        .onSuccess { results ->
          _ostRemoteSearchResults.value = results
          _ostRemoteSearching.value = false
          if (results.isEmpty()) {
            showToast("NO ONLINE MATCHES FOR \"$clean\"")
          }
        }
        .onFailure {
          _ostRemoteSearching.value = false
          showToast("ONLINE SEARCH UNAVAILABLE")
        }
    }
  }

  fun playOstTrack(track: OstTrack, queue: List<OstTrack>) {
    soundEngine.playUiPress()
    musicPlayer.playTrack(track, queue)
  }

  fun toggleMusicPlayPause() {
    soundEngine.playUiPress()
    musicPlayer.togglePlayPause()
  }

  fun skipMusicNext() {
    soundEngine.playUiSwitch()
    musicPlayer.skipNext()
  }

  fun skipMusicPrevious() {
    soundEngine.playUiSwitch()
    musicPlayer.skipPrevious()
  }

  fun seekMusicTo(positionMs: Long) {
    musicPlayer.seekTo(positionMs)
  }

  fun toggleMusicShuffle() {
    soundEngine.playUiSwitch()
    musicPlayer.toggleShuffle()
  }

  fun cycleMusicRepeatMode() {
    soundEngine.playUiSwitch()
    musicPlayer.cycleRepeatMode()
  }

  fun stopMusicPlayback() {
    soundEngine.playUiBack()
    musicPlayer.stopPlayback()
  }

  fun addCustomLocalAudioTrack(
    uri: Uri,
    customTitle: String,
    artist: String,
    game: PersonaThemeMode,
    version: OstVersionTier,
    resolvedDisplayName: String?
  ) {
    val fallbackTitle = resolvedDisplayName
      ?.substringBeforeLast('.')
      ?.trim()
      ?.takeIf { it.isNotEmpty() }
      ?: "Local OST Track"
    val track = ostCatalogRepository.createCustomTrack(
      title = customTitle.trim().ifBlank { fallbackTitle },
      artist = artist,
      game = game,
      version = version,
      streamUrl = uri.toString()
    )
    val updated = listOf(track) + _customOstTracks.value
    _customOstTracks.value = updated
    ostCatalogRepository.saveCustomTracks(updated)
    soundEngine.playUiPress()
    showToast("ADDED TO ${version.shortLabelFor(game).uppercase()}")
  }

  fun addCustomStreamUrlTrack(
    title: String,
    artist: String,
    streamUrl: String,
    game: PersonaThemeMode,
    version: OstVersionTier
  ) {
    val cleanUrl = streamUrl.trim()
    val validScheme = cleanUrl.startsWith("https://", ignoreCase = true) ||
      cleanUrl.startsWith("http://", ignoreCase = true) ||
      cleanUrl.startsWith("content://", ignoreCase = true)
    if (!validScheme) {
      soundEngine.playUiBack()
      showToast("ENTER A VALID HTTP/HTTPS AUDIO URL")
      return
    }
    val track = ostCatalogRepository.createCustomTrack(
      title = title,
      artist = artist,
      game = game,
      version = version,
      streamUrl = cleanUrl
    )
    val updated = listOf(track) + _customOstTracks.value
    _customOstTracks.value = updated
    ostCatalogRepository.saveCustomTracks(updated)
    soundEngine.playUiPress()
    showToast("CUSTOM TRACK ADDED")
  }

  fun deleteCustomOstTrack(trackId: String) {
    soundEngine.playUiBack()
    val updated = _customOstTracks.value.filterNot { it.id == trackId }
    _customOstTracks.value = updated
    ostCatalogRepository.saveCustomTracks(updated)
    if (musicPlaybackState.value.currentTrack?.id == trackId) {
      musicPlayer.stopPlayback()
    }
    showToast("CUSTOM TRACK REMOVED")
  }

  fun downloadOstTrack(track: OstTrack) {
    soundEngine.playUiPress()
    viewModelScope.launch {
      ostLibraryManager.downloadTrack(track)
        .onSuccess { rec ->
          val mb = String.format(java.util.Locale.US, "%.1f", rec.sizeBytes / (1024.0 * 1024.0))
          showToast(
            if (rec.exportedToDownloads) "SAVED OFFLINE & DOWNLOADS (${mb}MB)"
            else "SAVED FOR OFFLINE (${mb}MB)"
          )
        }
        .onFailure { err ->
          showToast(err.localizedMessage ?: "UNABLE TO DOWNLOAD TRACK")
        }
    }
  }

  fun downloadTracksOfflineBatch(tracks: List<OstTrack>) {
    val pending = tracks.count { ostLibraryManager.offlineUriForTrack(it.id) == null }
    if (pending == 0) {
      showToast("ALL TRACKS ALREADY SAVED OFFLINE")
      return
    }
    soundEngine.playUiPress()
    showToast("DOWNLOADING $pending TRACK(S) FOR OFFLINE...")
    ostLibraryManager.downloadTracksSequentially(
      tracks = tracks,
      onAllFinished = { ok, total ->
        if (total > 0) {
          showToast("OFFLINE READY: $ok/$total TRACKS SAVED")
        }
      }
    )
  }

  fun deleteOfflineOstTrack(trackId: String) {
    soundEngine.playUiBack()
    viewModelScope.launch {
      ostLibraryManager.deleteOfflineTrack(trackId)
      showToast("REMOVED FROM OFFLINE STORAGE")
    }
  }

  fun createPlaylist(name: String, initialTrack: OstTrack? = null) {
    soundEngine.playUiPress()
    viewModelScope.launch {
      val created = ostLibraryManager.createPlaylist(name, initialTrack)
      if (initialTrack != null) {
        showToast("ADDED TO \"${created.name.uppercase()}\"")
      } else {
        showToast("CREATED PLAYLIST \"${created.name.uppercase()}\"")
      }
    }
  }

  fun renamePlaylist(playlistId: String, newName: String) {
    soundEngine.playUiPress()
    viewModelScope.launch {
      if (ostLibraryManager.renamePlaylist(playlistId, newName)) {
        showToast("PLAYLIST RENAMED")
      }
    }
  }

  fun deletePlaylist(playlistId: String) {
    soundEngine.playUiBack()
    viewModelScope.launch {
      if (_selectedPlaylistId.value == playlistId) {
        _selectedPlaylistId.value = null
      }
      if (ostLibraryManager.deletePlaylist(playlistId)) {
        showToast("PLAYLIST DELETED")
      }
    }
  }

  fun addTrackToPlaylist(playlistId: String, track: OstTrack) {
    soundEngine.playUiPress()
    viewModelScope.launch {
      val playlistName = ostPlaylists.value.firstOrNull { it.id == playlistId }?.name ?: "Playlist"
      val added = ostLibraryManager.addTrackToPlaylist(playlistId, track)
      if (added) {
        showToast("ADDED TO ${playlistName.uppercase()}")
      } else {
        showToast("ALREADY IN ${playlistName.uppercase()}")
      }
    }
  }

  fun removeTrackFromPlaylist(playlistId: String, trackId: String) {
    soundEngine.playUiBack()
    viewModelScope.launch {
      if (ostLibraryManager.removeTrackFromPlaylist(playlistId, trackId)) {
        showToast("REMOVED FROM PLAYLIST")
      }
    }
  }

  fun playPlaylist(playlist: OstPlaylist, shuffle: Boolean = false) {
    if (playlist.tracks.isEmpty()) {
      soundEngine.playUiBack()
      showToast("PLAYLIST IS EMPTY")
      return
    }
    soundEngine.playUiPress()
    if (shuffle && !musicPlaybackState.value.shuffleEnabled) {
      musicPlayer.toggleShuffle()
    }
    val startTrack = if (shuffle) playlist.tracks.random() else playlist.tracks.first()
    musicPlayer.playTrack(startTrack, playlist.tracks)
  }

  override fun onCleared() {
    super.onCleared()
    soundEngine.releaseAll()
    musicPlayer.release()
  }

  private companion object {
    const val TAG = "PersonaVM"
    const val STOP_TIMEOUT_MS = 5000L
  }
}
