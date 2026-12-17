package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import com.example.ui.theme.PersonaIcons
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.PersonaMusicPlayer
import com.example.audio.PersonaSoundEngine
import com.example.data.AppPreferences
import com.example.data.CalendarEventsRepository
import com.example.data.OstCatalogRepository
import com.example.data.OstLibraryManager
import com.example.data.PersonaRepository
import com.example.data.attemptAutoSignIn
import com.example.data.authStateFlow
import com.example.data.signOutUser
import com.example.model.DayPeriod
import com.example.model.LunarClockHelper
import com.example.model.MainTab
import com.example.model.MusicPlaybackUiState
import com.example.model.OstLibrarySection
import com.example.model.P4WeatherCondition
import com.example.model.PersonaThemeMode
import com.example.model.SocialLink
import com.example.ui.components.AddEditBondDialog
import com.example.ui.components.AddStatTaskDialog
import com.example.ui.components.BrokenBondCinematicOverlay
import com.example.ui.components.CompanionDossierOverlay
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.ContractAwakeningOverlay
import com.example.ui.components.DarkHourTransitionOverlay
import com.example.ui.components.DayTransitionOverlay
import com.example.ui.components.EventMemoryDialog
import com.example.ui.components.MidnightTvBroadcastDialog
import com.example.ui.components.MusicNoteParticlesLayer
import com.example.ui.components.NoteParticle
import com.example.ui.components.PersonaCalendarDialog
import com.example.ui.components.PersonaHeaderBar
import com.example.ui.components.PersonaToastBanner
import com.example.ui.components.RankUpCinematicOverlay
import com.example.ui.components.ReverseBondCinematicOverlay
import com.example.ui.components.TimeTransitionOverlay
import com.example.ui.components.VelvetFortuneDialog
import com.example.ui.screens.ArcanaCompendiumScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BondsListScreen
import com.example.ui.screens.MusicPlayerScreen
import com.example.ui.screens.SocialStatsScreen
import com.example.ui.screens.StatusHomeScreen
import com.example.ui.screens.SystemSettingsScreen
import com.example.ui.screens.gameAccentColor
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.CosmeticaFontFamily
import com.example.ui.theme.LibreFranklinFontFamily
import com.example.ui.theme.LocalIsDarkHour
import com.example.ui.theme.LocalIsMidnightChannel
import com.example.ui.theme.LocalPersonaPalette
import com.example.ui.theme.SLinkTheme
import com.example.viewmodel.PersonaViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      AppContent()
    }
  }
}

@Composable
fun AppContent() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val auth = remember { Firebase.auth }
  val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

  LaunchedEffect(Unit) {
    if (auth.currentUser == null) {
      val cm = CredentialManager.create(context)
      attemptAutoSignIn(
        context = context,
        credentialManager = cm,
        onAuthSuccess = {},
        onUnauthenticated = {},
        scope = scope
      )
    }
  }

  val user = currentUser
  if (user == null) {
    SLinkTheme {
      AuthScreen(onAuthSuccess = {})
    }
  } else {
    val uid = user.uid
    key(uid) {
      val vm: PersonaViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
          initializer {
            val app = checkNotNull(this[APPLICATION_KEY]) {
              "APPLICATION_KEY missing from CreationExtras"
            }
            val databaseId = app.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(databaseId)
            val repo = PersonaRepository(db)
            val soundEngine = PersonaSoundEngine(app)
            val appPreferences = AppPreferences(app)
            val calendarEventsRepo = CalendarEventsRepository(app)
            val ostCatalogRepo = OstCatalogRepository(appPreferences)
            val ostLibraryManager = OstLibraryManager(app, appPreferences, ostCatalogRepo)
            val musicPlayer = PersonaMusicPlayer(
              context = app,
              initialBackgroundAudioEnabled = appPreferences.backgroundAudioEnabled,
              offlineUriLookup = { trackId -> ostLibraryManager.offlineUriForTrack(trackId) },
              trackStreamResolver = { track, force ->
                ostCatalogRepo.resolveKhinsiderTrackStream(track, forceRefresh = force)
              }
            )
            PersonaViewModel(
              repository = repo,
              soundEngine = soundEngine,
              appPreferences = appPreferences,
              calendarEventsRepository = calendarEventsRepo,
              ostCatalogRepository = ostCatalogRepo,
              ostLibraryManager = ostLibraryManager,
              musicPlayer = musicPlayer,
              currentUserId = uid
            )
          }
        }
      )
      SLinkMainApp(
        viewModel = vm,
        userEmail = user.email,
        onSignOut = {
          val cm = CredentialManager.create(context)
          signOutUser(cm, scope)
        }
      )
    }
  }
}

@Composable
fun SLinkMainApp(
  viewModel: PersonaViewModel,
  userEmail: String?,
  onSignOut: () -> Unit
) {
  val context = LocalContext.current
  val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
  val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
  val linksState by viewModel.socialLinksState.collectAsStateWithLifecycle()
  val filteredLinks by viewModel.filteredLinks.collectAsStateWithLifecycle()
  val recentLinks by viewModel.recentLinks.collectAsStateWithLifecycle()
  val statsMap by viewModel.activeThemeStats.collectAsStateWithLifecycle()
  val statTasks by viewModel.activeThemeTasks.collectAsStateWithLifecycle()
  val activeStatPulse by viewModel.lastStatPulse.collectAsStateWithLifecycle()
  val activeDetailLink by viewModel.activeDetailLink.collectAsStateWithLifecycle()
  val contractCeremony by viewModel.contractCeremony.collectAsStateWithLifecycle()
  val rankUpCelebration by viewModel.rankUpCelebration.collectAsStateWithLifecycle()
  val reverseCelebration by viewModel.reverseCelebration.collectAsStateWithLifecycle()
  val brokenCelebration by viewModel.brokenCelebration.collectAsStateWithLifecycle()
  val eventMemoryTarget by viewModel.eventMemoryTarget.collectAsStateWithLifecycle()
  val timeSlashPeriod by viewModel.timeSlashPeriod.collectAsStateWithLifecycle()
  val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
  val hasCustomAudio by viewModel.hasCustomAudio.collectAsStateWithLifecycle()
  val sfxEnabled by viewModel.sfxEnabled.collectAsStateWithLifecycle()
  val bgmEnabled by viewModel.bgmEnabled.collectAsStateWithLifecycle()
  val romanceRouteEnabled by viewModel.romanceRouteEnabled.collectAsStateWithLifecycle()
  val allowDuplicateArcana by viewModel.allowDuplicateArcana.collectAsStateWithLifecycle()
  val afterSchoolStartMinutes by viewModel.afterSchoolStartMinutes.collectAsStateWithLifecycle()
  val developerSettingsEnabled by viewModel.developerSettingsEnabled.collectAsStateWithLifecycle()
  val simulatedHourOverride by viewModel.simulatedHourOverride.collectAsStateWithLifecycle()
  val forceDayTransitionOnResume by viewModel.forceDayTransitionOnResume.collectAsStateWithLifecycle()
  val currentClockDate by viewModel.currentClockDate.collectAsStateWithLifecycle()
  val darkHourStrikeActive by viewModel.darkHourStrikeActive.collectAsStateWithLifecycle()
  val dayTransitionTarget by viewModel.dayTransitionTarget.collectAsStateWithLifecycle()
  val calendarModalVisible by viewModel.calendarModalVisible.collectAsStateWithLifecycle()
  val calendarSnapshot by viewModel.calendarSnapshot.collectAsStateWithLifecycle()
  val velvetFortune by viewModel.velvetFortune.collectAsStateWithLifecycle()
  val p4WeatherOverride by viewModel.p4WeatherOverride.collectAsStateWithLifecycle()
  val crtScanlinesEnabled by viewModel.crtScanlinesEnabled.collectAsStateWithLifecycle()
  val midnightTvBlurb by viewModel.midnightTvBlurb.collectAsStateWithLifecycle()
  val selectedMusicGame by viewModel.selectedMusicGame.collectAsStateWithLifecycle()
  val selectedMusicVersion by viewModel.selectedMusicVersion.collectAsStateWithLifecycle()
  val musicSearchQuery by viewModel.musicSearchQuery.collectAsStateWithLifecycle()
  val showCustomTracksOnly by viewModel.showCustomTracksOnly.collectAsStateWithLifecycle()
  val ostCatalogBySection by viewModel.ostCatalogBySection.collectAsStateWithLifecycle()
  val ostLoadStateBySection by viewModel.ostLoadStateBySection.collectAsStateWithLifecycle()
  val khinsiderActiveAlbumBySection by viewModel.khinsiderActiveAlbumBySection.collectAsStateWithLifecycle()
  val khinsiderAlbumVariantsBySection by viewModel.khinsiderAlbumVariantsBySection.collectAsStateWithLifecycle()
  val khinsiderAlbumSearchResults by viewModel.khinsiderAlbumSearchResults.collectAsStateWithLifecycle()
  val isSearchingKhinsiderAlbums by viewModel.isSearchingKhinsiderAlbums.collectAsStateWithLifecycle()
  val ostRemoteSearchResults by viewModel.ostRemoteSearchResults.collectAsStateWithLifecycle()
  val ostRemoteSearching by viewModel.ostRemoteSearching.collectAsStateWithLifecycle()
  val customOstTracks by viewModel.customOstTracks.collectAsStateWithLifecycle()
  val backgroundAudioEnabled by viewModel.backgroundAudioEnabled.collectAsStateWithLifecycle()
  val musicLibrarySection by viewModel.musicLibrarySection.collectAsStateWithLifecycle()
  val selectedPlaylistId by viewModel.selectedPlaylistId.collectAsStateWithLifecycle()
  val ostDownloadStates by viewModel.ostDownloadStates.collectAsStateWithLifecycle()
  val offlineOstRecords by viewModel.offlineOstRecords.collectAsStateWithLifecycle()
  val ostPlaylists by viewModel.ostPlaylists.collectAsStateWithLifecycle()
  val musicPlaybackState by viewModel.musicPlaybackState.collectAsStateWithLifecycle()

  val notificationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    if (!granted) {
      viewModel.showToast("NOTIFICATION CONTROLS DISABLED — AUDIO STILL PLAYS")
    }
  }
  var promptedNotificationPerm by remember { mutableStateOf(false) }

  fun ensureBackgroundNotificationPermissionIfNeeded() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !promptedNotificationPerm) {
      val granted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS
      ) == PackageManager.PERMISSION_GRANTED
      if (!granted) {
        promptedNotificationPerm = true
        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
      }
    }
  }

  val calendarPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    viewModel.refreshCalendarReminders()
    if (granted) {
      viewModel.showToast("DEVICE CALENDAR SYNCED")
    } else {
      viewModel.showToast("CALENDAR PERMISSION DENIED")
    }
  }

  val activePeriod = remember(currentClockDate, afterSchoolStartMinutes) {
    LunarClockHelper.currentPeriodAndClock(currentClockDate, afterSchoolStartMinutes).first
  }

  val isDarkHour = remember(themeMode, activePeriod) {
    themeMode == PersonaThemeMode.P3 && activePeriod == DayPeriod.DARK_HOUR
  }

  val isMidnightChannel = remember(themeMode, activePeriod) {
    themeMode == PersonaThemeMode.P4 && activePeriod == DayPeriod.DARK_HOUR
  }

  val resolvedP4Weather = remember(p4WeatherOverride, activePeriod, currentClockDate) {
    P4WeatherCondition.resolveFor(p4WeatherOverride, activePeriod, currentClockDate)
  }

  val lifecycleOwner = LocalLifecycleOwner.current
  DisposableEffect(lifecycleOwner, viewModel) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_RESUME -> viewModel.setAppForeground(true)
        Lifecycle.Event.ON_PAUSE -> viewModel.setAppForeground(false)
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
    }
  }

  var bondDialogVisible by remember { mutableStateOf(false) }
  var statTaskDialogVisible by remember { mutableStateOf(false) }
  var editingBond by remember { mutableStateOf<SocialLink?>(null) }
  var preselectedArcana by remember { mutableStateOf<String?>(null) }
  var confirmResetVisible by remember { mutableStateOf(false) }
  var confirmSeverBond by remember { mutableStateOf<SocialLink?>(null) }
  var rootContainerSize by remember { mutableStateOf(IntSize.Zero) }

  val particles = remember { mutableStateListOf<NoteParticle>() }
  var particleIdCounter by remember { mutableLongStateOf(0L) }
  val noteSymbols = remember { listOf("♪", "♫", "♬", "♩") }
  fun spawnNoteBurst(origin: androidx.compose.ui.geometry.Offset, count: Int) {
    val safeCount = count.coerceIn(1, 3)
    val drifts = when (safeCount) {
      1 -> listOf(0f)
      2 -> listOf(-26f, 26f)
      else -> listOf(-42f, 0f, 42f)
    }
    drifts.forEachIndexed { idx, drift ->
      particleIdCounter += 1L
      val sym = noteSymbols[(particleIdCounter % noteSymbols.size).toInt()]
      val noteColor = when (themeMode) {
        com.example.model.PersonaThemeMode.P3 -> if (idx % 2 == 0) Color.White else Color(0xFF47DBFF)
        com.example.model.PersonaThemeMode.P4 -> if (idx % 2 == 0) Color(0xFF1C1611) else Color(0xFFFF8F00)
        com.example.model.PersonaThemeMode.P5 -> if (idx % 2 == 0) Color(0xFFFFD600) else Color(0xFFFF1A24)
      }
      particles.add(
        NoteParticle(
          id = particleIdCounter,
          symbol = sym,
          origin = origin,
          driftX = drift,
          delayMs = idx * 75L,
          tintOverride = noteColor
        )
      )
    }
  }

  val audioPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri ->
    if (uri != null) {
      viewModel.saveCustomAudio(uri)
    }
  }

  val exportJsonLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/json")
  ) { uri ->
    if (uri != null) {
      try {
        val json = viewModel.buildBackupJson()
        context.contentResolver.openOutputStream(uri)?.use { out ->
          out.write(json.toByteArray(Charsets.UTF_8))
        }
        viewModel.showToast("BACKUP FILE DOWNLOADED")
      } catch (_: Exception) {
        viewModel.showToast("FAILED TO WRITE BACKUP FILE")
      }
    }
  }

  val importJsonLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri ->
    if (uri != null) {
      try {
        val jsonText = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
        if (!jsonText.isNullOrBlank()) {
          viewModel.importBackupJson(jsonText)
        } else {
          viewModel.showToast("EMPTY BACKUP FILE")
        }
      } catch (_: Exception) {
        viewModel.showToast("UNABLE TO READ BACKUP FILE")
      }
    }
  }

  SLinkTheme(mode = themeMode) {
    CompositionLocalProvider(
      LocalIsDarkHour provides isDarkHour,
      LocalIsMidnightChannel provides isMidnightChannel
    ) {
      val palette = LocalPersonaPalette.current

      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(palette.appBackgroundBrush)
          .onSizeChanged { rootContainerSize = it }
      ) {
        Column(modifier = Modifier.fillMaxSize()) {
          PersonaHeaderBar(
            currentDate = currentClockDate,
            afterSchoolStartMinutes = afterSchoolStartMinutes,
            upcomingReminder = calendarSnapshot.primaryReminder,
            p4WeatherOverride = p4WeatherOverride,
            onDateTimeClick = { viewModel.openCalendarModal() },
            modifier = Modifier.zIndex(2f)
          )

        Box(modifier = Modifier.weight(1f).zIndex(0f)) {
          when (selectedTab) {
            MainTab.STATUS -> StatusHomeScreen(
              themeMode = themeMode,
              statsMap = statsMap,
              recentLinks = recentLinks,
              linksState = linksState,
              calendarSnapshot = calendarSnapshot,
              p4Weather = resolvedP4Weather,
              onRequestCalendarPermission = {
                calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
              },
              onOpenCalendarClick = { viewModel.openCalendarModal() },
              onQuickAddClick = {
                viewModel.playMenuOpen()
                editingBond = null
                preselectedArcana = null
                bondDialogVisible = true
              },
              onOpenStatsClick = { viewModel.selectTab(MainTab.STATS) },
              onViewAllBondsClick = { viewModel.selectTab(MainTab.BONDS) },
              onBondClick = { viewModel.openDetail(it.id) }
            )

            MainTab.BONDS -> BondsListScreen(
              searchQuery = searchQuery,
              sortOption = sortOption,
              filteredLinks = filteredLinks,
              linksState = linksState,
              onSearchChange = { viewModel.updateSearchQuery(it) },
              onSortChange = { viewModel.updateSortOption(it) },
              onEstablishBondClick = {
                viewModel.playMenuOpen()
                editingBond = null
                preselectedArcana = null
                bondDialogVisible = true
              },
              onBondClick = { viewModel.openDetail(it.id) }
            )

            MainTab.ARCANA -> ArcanaCompendiumScreen(
              linksState = linksState,
              allowDuplicateArcana = allowDuplicateArcana,
              onEstablishBondForArcana = { arcanaKey ->
                viewModel.playMenuOpen()
                editingBond = null
                preselectedArcana = arcanaKey
                bondDialogVisible = true
              },
              onOpenExistingBond = { link ->
                viewModel.openDetail(link.id)
              }
            )

            MainTab.STATS -> SocialStatsScreen(
              themeMode = themeMode,
              statsMap = statsMap,
              statTasks = statTasks,
              activePulse = activeStatPulse,
              onTrainStat = { def, cur, delta, origin ->
                spawnNoteBurst(origin, delta)
                viewModel.trainStat(def, cur, delta)
              },
              onAddTaskClick = {
                viewModel.playMenuOpen()
                statTaskDialogVisible = true
              },
              onCompleteTask = { task, origin ->
                spawnNoteBurst(origin, task.pointsInt)
                viewModel.completeStatTask(task)
              },
              onDeleteTask = { taskId ->
                viewModel.deleteStatTask(taskId)
              }
            )

            MainTab.MUSIC -> {
              if (musicLibrarySection == OstLibrarySection.PLAYLISTS && selectedPlaylistId != null) {
                BackHandler {
                  viewModel.closePlaylist()
                }
              }
              MusicPlayerScreen(
                selectedGame = selectedMusicGame,
                selectedVersion = selectedMusicVersion,
                searchQuery = musicSearchQuery,
                showCustomTracksOnly = showCustomTracksOnly,
                librarySection = musicLibrarySection,
                selectedPlaylistId = selectedPlaylistId,
                backgroundAudioEnabled = backgroundAudioEnabled,
                catalogBySection = ostCatalogBySection,
                loadStateBySection = ostLoadStateBySection,
                activeAlbumBySection = khinsiderActiveAlbumBySection,
                albumVariantsBySection = khinsiderAlbumVariantsBySection,
                khinsiderSearchResults = khinsiderAlbumSearchResults,
                isSearchingKhinsider = isSearchingKhinsiderAlbums,
                remoteSearchResults = ostRemoteSearchResults,
                isRemoteSearching = ostRemoteSearching,
                customTracks = customOstTracks,
                downloadStates = ostDownloadStates,
                offlineRecords = offlineOstRecords,
                playlists = ostPlaylists,
                playbackState = musicPlaybackState,
                onSelectGame = { viewModel.selectMusicGame(it) },
                onSelectVersion = { viewModel.selectMusicVersion(it) },
                onSelectLibrarySection = { viewModel.selectMusicLibrarySection(it) },
                onToggleBackgroundAudio = { enabled ->
                  if (enabled) ensureBackgroundNotificationPermissionIfNeeded()
                  viewModel.setBackgroundAudioEnabled(enabled)
                },
                onSearchQueryChange = { viewModel.updateMusicSearchQuery(it) },
                onRemoteSearch = { viewModel.searchOstRemote(it) },
                onSearchKhinsiderAlbums = { viewModel.searchKhinsiderAlbums(it) },
                onSelectKhinsiderAlbum = { viewModel.selectKhinsiderAlbumVariant(it) },
                onRetryKhinsider = { viewModel.retryKhinsiderSection() },
                onUseItunesFallback = { viewModel.switchSectionToItunesFallback() },
                onToggleCustomOnly = { viewModel.toggleCustomTracksOnly() },
                onRefreshSection = { viewModel.ensureOstSectionLoaded(forceRefresh = true) },
                onPlayTrack = { track, queue ->
                  if (backgroundAudioEnabled) ensureBackgroundNotificationPermissionIfNeeded()
                  viewModel.playOstTrack(track, queue)
                },
                onTogglePlayPause = {
                  if (backgroundAudioEnabled) ensureBackgroundNotificationPermissionIfNeeded()
                  viewModel.toggleMusicPlayPause()
                },
                onSkipNext = { viewModel.skipMusicNext() },
                onSkipPrevious = { viewModel.skipMusicPrevious() },
                onSeekTo = { viewModel.seekMusicTo(it) },
                onToggleShuffle = { viewModel.toggleMusicShuffle() },
                onCycleRepeat = { viewModel.cycleMusicRepeatMode() },
                onStopPlayback = { viewModel.stopMusicPlayback() },
                onDownloadTrack = { viewModel.downloadOstTrack(it) },
                onDownloadBatch = { viewModel.downloadTracksOfflineBatch(it) },
                onDeleteOfflineTrack = { viewModel.deleteOfflineOstTrack(it) },
                onOpenPlaylist = { viewModel.openPlaylist(it) },
                onClosePlaylist = { viewModel.closePlaylist() },
                onCreatePlaylist = { name, initialTrack -> viewModel.createPlaylist(name, initialTrack) },
                onRenamePlaylist = { id, newName -> viewModel.renamePlaylist(id, newName) },
                onDeletePlaylist = { viewModel.deletePlaylist(it) },
                onAddTrackToPlaylist = { playlistId, track -> viewModel.addTrackToPlaylist(playlistId, track) },
                onRemoveTrackFromPlaylist = { playlistId, trackId ->
                  viewModel.removeTrackFromPlaylist(playlistId, trackId)
                },
                onPlayPlaylist = { playlist, shuffle ->
                  if (backgroundAudioEnabled) ensureBackgroundNotificationPermissionIfNeeded()
                  viewModel.playPlaylist(playlist, shuffle)
                },
                onAddCustomLocalTrack = { uri, title, artist, game, version, displayName ->
                  viewModel.addCustomLocalAudioTrack(uri, title, artist, game, version, displayName)
                },
                onAddCustomStreamUrlTrack = { title, artist, url, game, version ->
                  viewModel.addCustomStreamUrlTrack(title, artist, url, game, version)
                },
                onDeleteCustomTrack = { viewModel.deleteCustomOstTrack(it) }
              )
            }

            MainTab.SYSTEM -> {
              val activeBondCount = (linksState as? com.example.model.UiState.Success)?.data?.size ?: 0
              SystemSettingsScreen(
                activeTheme = themeMode,
                hasCustomAudio = hasCustomAudio,
                sfxEnabled = sfxEnabled,
                bgmEnabled = bgmEnabled,
                backgroundAudioEnabled = backgroundAudioEnabled,
                romanceRouteEnabled = romanceRouteEnabled,
                allowDuplicateArcana = allowDuplicateArcana,
                afterSchoolStartMinutes = afterSchoolStartMinutes,
                developerSettingsEnabled = developerSettingsEnabled,
                simulatedHourOverride = simulatedHourOverride,
                forceDayTransitionOnResume = forceDayTransitionOnResume,
                p4WeatherOverride = p4WeatherOverride,
                crtScanlinesEnabled = crtScanlinesEnabled,
                currentClockDate = currentClockDate,
                activeBondCount = activeBondCount,
                userEmail = userEmail,
                onSelectTheme = { viewModel.setTheme(it) },
                onToggleSfx = { viewModel.setSfxEnabled(it) },
                onToggleBgm = { viewModel.setBgmEnabled(it) },
                onToggleBackgroundAudio = { enabled ->
                  if (enabled) ensureBackgroundNotificationPermissionIfNeeded()
                  viewModel.setBackgroundAudioEnabled(enabled)
                },
                onToggleRomanceRoute = { viewModel.setRomanceRouteEnabled(it) },
                onToggleAllowDuplicateArcana = { viewModel.setAllowDuplicateArcana(it) },
                onUpdateAfterSchoolStartMinutes = { viewModel.setAfterSchoolStartMinutes(it) },
                onToggleDeveloperSettings = { viewModel.setDeveloperSettingsEnabled(it) },
                onSelectSimulatedHour = { viewModel.setSimulatedHourOverride(it) },
                onToggleForceDayTransition = { viewModel.setForceDayTransitionOnResume(it) },
                onSelectP4WeatherOverride = { viewModel.setP4WeatherOverride(it) },
                onToggleCrtScanlines = { viewModel.setCrtScanlinesEnabled(it) },
                onPreviewDarkHour = { viewModel.triggerDarkHourStrike(isPreview = true) },
                onPreviewDayTransition = { viewModel.triggerDayTransition(currentClockDate) },
                onPreviewTimeTransition = { viewModel.triggerTimeTransition() },
                onPreviewRankUpSplash = { viewModel.previewRankUpSplash() },
                onPreviewContractAwakening = { viewModel.playContractVow("Fool", isMaxRank = false) },
                onPreviewStatPulse = { viewModel.triggerStatPulsePreview() },
                onDrawVelvetFortune = { viewModel.drawVelvetFortune() },
                onTriggerNoteShower = {
                  val w = rootContainerSize.width.takeIf { it > 0 }?.toFloat() ?: 900f
                  val h = rootContainerSize.height.takeIf { it > 0 }?.toFloat() ?: 1600f
                  spawnNoteBurst(Offset(w * 0.25f, h * 0.52f), 3)
                  spawnNoteBurst(Offset(w * 0.50f, h * 0.42f), 3)
                  spawnNoteBurst(Offset(w * 0.75f, h * 0.55f), 3)
                  viewModel.playNoteShowerSfx()
                },
                onTriggerMidnightTvBroadcast = { viewModel.triggerMidnightTvBroadcast() },
                onResetDevOverrides = { viewModel.resetDeveloperOverrides() },
                onResetDailyLocks = { viewModel.resetDailyOverlayLocks() },
                onForceCalendarSync = {
                  viewModel.refreshCalendarReminders()
                  viewModel.showToast("CALENDAR SYNCED")
                },
                onLoadAudioClick = {
                  viewModel.playMenuOpen()
                  audioPickerLauncher.launch(arrayOf("audio/*"))
                },
                onPreviewAudioClick = { viewModel.previewContractAudio() },
                onClearAudioClick = { viewModel.clearCustomAudio() },
                onExportJsonClick = {
                  viewModel.playMenuOpen()
                  val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                  exportJsonLauncher.launch("Persona_Backup_$stamp.json")
                },
                onImportJsonClick = {
                  viewModel.playMenuOpen()
                  importJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                },
                onResetDataClick = {
                  viewModel.playMenuOpen()
                  confirmResetVisible = true
                },
                onSignOutClick = {
                  viewModel.playUiBack()
                  onSignOut()
                }
              )
            }
          }
        }

        if (musicPlaybackState.currentTrack != null && selectedTab != MainTab.MUSIC) {
          MiniMusicPlayerBar(
            playbackState = musicPlaybackState,
            onExpandMusicTab = { viewModel.selectTab(MainTab.MUSIC) },
            onTogglePlayPause = { viewModel.toggleMusicPlayPause() },
            onSkipNext = { viewModel.skipMusicNext() },
            onStopPlayback = { viewModel.stopMusicPlayback() },
            modifier = Modifier.zIndex(2f)
          )
        }

        PersonaBottomNavBar(
          selectedTab = selectedTab,
          onSelectTab = { viewModel.selectTab(it) },
          modifier = Modifier.zIndex(2f)
        )
      }

      // Full-screen Companion Dossier
      activeDetailLink?.let { link ->
        val navList = filteredLinks.takeIf { it.any { item -> item.id == link.id } }
          ?: ((linksState as? com.example.model.UiState.Success)?.data ?: emptyList())
        val currentIdx = navList.indexOfFirst { it.id == link.id }
        val hasMultiple = navList.size > 1 && currentIdx >= 0

        CompanionDossierOverlay(
          link = link,
          onBack = { viewModel.closeDetail() },
          onEdit = {
            viewModel.playMenuOpen()
            editingBond = link
            preselectedArcana = null
            bondDialogVisible = true
          },
          onSever = {
            viewModel.playMenuOpen()
            confirmSeverBond = link
          },
          onContractVow = { viewModel.playContractVow(link.arcana, isMaxRank = link.rankInt >= 10) },
          onRankUp = { viewModel.triggerRankUp(link) },
          onReverse = { viewModel.triggerReverseBond(link) },
          onReconcile = { viewModel.triggerReconcileBond(link) },
          onPrevLink = if (hasMultiple) {
            {
              val prevIdx = (currentIdx - 1 + navList.size) % navList.size
              viewModel.switchDetail(navList[prevIdx].id)
            }
          } else null,
          onNextLink = if (hasMultiple) {
            {
              val nextIdx = (currentIdx + 1) % navList.size
              viewModel.switchDetail(navList[nextIdx].id)
            }
          } else null
        )
      }

      // Velvet Room Awakening Ceremony (New Bond or Rank 10 Maxed)
      contractCeremony?.let { ceremony ->
        ContractAwakeningOverlay(
          ceremony = ceremony,
          onDismiss = { viewModel.dismissContractScene() }
        )
      }

      // Rank-Up Splash Screen
      rankUpCelebration?.let { celebration ->
        RankUpCinematicOverlay(
          celebration = celebration,
          onContinue = { viewModel.dismissRankUpSplash() }
        )
      }

      // Manual Social Link Reverse Splash Screen
      reverseCelebration?.let { celebration ->
        ReverseBondCinematicOverlay(
          celebration = celebration,
          onContinue = { viewModel.dismissReverseSplash() }
        )
      }

      // Broken Social Link Severing Animation Overlay
      brokenCelebration?.let { celebration ->
        BrokenBondCinematicOverlay(
          celebration = celebration,
          onContinue = { viewModel.dismissBrokenSplash() }
        )
      }

      // P3R Diagonal Slash / P4G Channel-Flip Time-Change Transition
      TimeTransitionOverlay(
        period = timeSlashPeriod,
        p4Weather = resolvedP4Weather
      )

      // Interactive Calendar Modal
      if (calendarModalVisible) {
        PersonaCalendarDialog(
          currentDate = currentClockDate,
          afterSchoolStartMinutes = afterSchoolStartMinutes,
          calendarSnapshot = calendarSnapshot,
          onRequestCalendarPermission = {
            calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
          },
          onRefreshCalendar = {
            viewModel.refreshCalendarReminders()
            viewModel.showToast("CALENDAR REFRESHED")
          },
          onAddCustomDeadline = { title, year, month, day, note ->
            viewModel.addCustomDeadline(title, year, month, day, note)
          },
          onRemoveCustomDeadline = { id ->
            viewModel.removeCustomDeadline(id)
          },
          onDismiss = { viewModel.closeCalendarModal() }
        )
      }

      // Midnight Dark Hour (P3) / Midnight Channel (P4/P5) Overlay
      DarkHourTransitionOverlay(
        visible = darkHourStrikeActive,
        themeMode = themeMode,
        onDismiss = { viewModel.dismissDarkHourStrike() }
      )

      // Day Transition Screen (P3 Reload / P4G Forecast Calendar Slide)
      DayTransitionOverlay(
        date = dayTransitionTarget,
        themeMode = themeMode,
        p4Weather = resolvedP4Weather,
        onDismiss = { viewModel.dismissDayTransition() }
      )

      // Floating Stat-Up Musical Notes
      MusicNoteParticlesLayer(
        particles = particles,
        accentColor = palette.accentMain,
        onParticleExpired = { expiredId ->
          particles.removeAll { it.id == expiredId }
        }
      )

      // Toast Banner
      PersonaToastBanner(
        message = toastMessage,
        modifier = Modifier.align(Alignment.TopCenter)
      )

      // Add / Edit Bond Dialog
      if (bondDialogVisible) {
        val allExistingLinks = (linksState as? com.example.model.UiState.Success)?.data ?: emptyList()
        AddEditBondDialog(
          existingLink = editingBond,
          existingLinks = allExistingLinks,
          allowDuplicateArcana = allowDuplicateArcana,
          initialArcana = preselectedArcana,
          onDismiss = {
            viewModel.playMenuClose()
            bondDialogVisible = false
            preselectedArcana = null
          },
          onSubmit = { name, role, arcana, rank, desc ->
            val currentEdit = editingBond
            bondDialogVisible = false
            preselectedArcana = null
            if (currentEdit == null) {
              viewModel.addBond(name, role, arcana, rank, desc)
            } else {
              viewModel.updateBond(currentEdit, name, role, arcana, rank, desc)
            }
          }
        )
      }

      // Add Quick Stat Task Dialog
      if (statTaskDialogVisible) {
        AddStatTaskDialog(
          themeMode = themeMode,
          onDismiss = {
            viewModel.playMenuClose()
            statTaskDialogVisible = false
          },
          onSubmit = { title, statNames, points, isRepeatable ->
            statTaskDialogVisible = false
            viewModel.createStatTask(title, statNames, points, isRepeatable)
          }
        )
      }

      // Event Memory Prompt Dialog
      eventMemoryTarget?.let { target ->
        EventMemoryDialog(
          celebration = target,
          onSkip = { viewModel.skipEventMemory() },
          onSubmit = { note -> viewModel.submitEventMemory(note) }
        )
      }

      // Confirm Sever Bond
      confirmSeverBond?.let { target ->
        ConfirmActionDialog(
          title = "SEVER BOND",
          message = "Sever your Social Link with ${target.name} (${target.arcana})? This cannot be undone.",
          confirmLabel = "SEVER",
          isDestructive = true,
          onDismiss = {
            viewModel.playUiBack()
            confirmSeverBond = null
          },
          onConfirm = {
            confirmSeverBond = null
            viewModel.severBond(target)
          }
        )
      }

      // Confirm Reset All Data
      if (confirmResetVisible) {
        ConfirmActionDialog(
          title = "RESET ALL DATA",
          message = "Reset all tracked Social Links and Social Stats?",
          confirmLabel = "RESET",
          isDestructive = true,
          onDismiss = {
            viewModel.playUiBack()
            confirmResetVisible = false
          },
          onConfirm = {
            viewModel.playUiBack()
            confirmResetVisible = false
            viewModel.resetAllData()
          }
        )
      }

      // Velvet Fortune Reading Dialog (Developer Fun Extra)
      velvetFortune?.let { fortune ->
        VelvetFortuneDialog(
          fortune = fortune,
          onDrawAgain = { viewModel.drawVelvetFortune() },
          onDismiss = { viewModel.dismissVelvetFortune() }
        )
      }

      // Inaba Midnight TV Broadcast Dialog (Developer Fun Extra)
      midnightTvBlurb?.let { blurb ->
        MidnightTvBroadcastDialog(
          blurb = blurb,
          onZapChannel = { viewModel.triggerMidnightTvBroadcast() },
          onDismiss = { viewModel.dismissMidnightTvBroadcast() }
        )
      }

      // Non-blocking Retro CRT Scanlines overlay when toggled in Developer Settings
      if (developerSettingsEnabled && crtScanlinesEnabled) {
        Canvas(
          modifier = Modifier
            .fillMaxSize()
            .zIndex(99f)
        ) {
          val w = size.width
          val h = size.height
          val step = 5.dp.toPx()
          var y = 0f
          while (y < h) {
            drawLine(
              color = Color.Black.copy(alpha = 0.08f),
              start = Offset(0f, y),
              end = Offset(w, y),
              strokeWidth = 1.dp.toPx()
            )
            y += step
          }
        }
      }
    }
    }
  }
}

@Composable
private fun MiniMusicPlayerBar(
  playbackState: MusicPlaybackUiState,
  onExpandMusicTab: () -> Unit,
  onTogglePlayPause: () -> Unit,
  onSkipNext: () -> Unit,
  onStopPlayback: () -> Unit,
  modifier: Modifier = Modifier
) {
  val track = playbackState.currentTrack ?: return
  val palette = LocalPersonaPalette.current
  val isMidnightChannel = LocalIsMidnightChannel.current
  val barBg = when {
    palette.mode == PersonaThemeMode.P4 && isMidnightChannel -> Color(0xFF141414)
    else -> palette.navBg
  }
  val accent = gameAccentColor(track.game)
  val totalMs = playbackState.durationMs.coerceAtLeast(track.durationMs).coerceAtLeast(1L)
  val progress = (playbackState.positionMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)

  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(barBg)
      .testTag("mini_music_player_bar")
  ) {
    LinearProgressIndicator(
      progress = { progress },
      color = accent,
      trackColor = Color.White.copy(alpha = 0.16f),
      modifier = Modifier
        .fillMaxWidth()
        .height(2.5.dp)
    )
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(54.dp)
        .clickable(role = Role.Button, onClick = onExpandMusicTab)
        .padding(start = 10.dp, end = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Box(
        modifier = Modifier
          .size(34.dp)
          .clip(RoundedCornerShape(4.dp))
          .background(accent.copy(alpha = 0.22f))
          .border(1.dp, accent, RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = if (playbackState.isPlaying) PersonaIcons.GraphicEq else PersonaIcons.MusicNote,
          contentDescription = null,
          tint = accent,
          modifier = Modifier.size(18.dp)
        )
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = track.title,
          style = TextStyle(
            fontWeight = FontWeight.ExtraBold,
            fontSize = 13.sp,
            color = Color.White
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = if (playbackState.pausedByCeremony) {
            "${track.version.shortLabelFor(track.game)} • Auto-paused for scene"
          } else {
            "${track.version.shortLabelFor(track.game)} • ${track.artist}"
          },
          style = TextStyle(
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.72f)
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      IconButton(
        onClick = onTogglePlayPause,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("mini_player_play_pause_btn")
      ) {
        Icon(
          imageVector = if (playbackState.isPlaying) PersonaIcons.Pause else Icons.Default.PlayArrow,
          contentDescription = if (playbackState.isPlaying) "Pause OST" else "Play OST",
          tint = accent
        )
      }

      IconButton(
        onClick = onSkipNext,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("mini_player_next_btn")
      ) {
        Icon(
          imageVector = PersonaIcons.SkipNext,
          contentDescription = "Next OST track",
          tint = Color.White
        )
      }

      IconButton(
        onClick = onStopPlayback,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("mini_player_close_btn")
      ) {
        Icon(
          imageVector = Icons.Default.Close,
          contentDescription = "Close mini player",
          tint = Color.White.copy(alpha = 0.7f),
          modifier = Modifier.size(18.dp)
        )
      }
    }
  }
}

@Composable
private fun PersonaBottomNavBar(
  selectedTab: MainTab,
  onSelectTab: (MainTab) -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalPersonaPalette.current
  val isDarkHour = LocalIsDarkHour.current
  val navBgColor = if (palette.mode == PersonaThemeMode.P3 && isDarkHour) {
    Color(0xFF041709)
  } else {
    palette.navBg
  }
  val navDividerColor = if (palette.mode == PersonaThemeMode.P3 && isDarkHour) {
    Color(0xFF39FF66)
  } else {
    palette.borderColor
  }
  val activeTintColor = if (palette.mode == PersonaThemeMode.P3 && isDarkHour) {
    Color(0xFF56FF7A)
  } else {
    palette.navActive
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(navBgColor)
      .navigationBarsPadding()
  ) {
    HorizontalDivider(thickness = 2.dp, color = navDividerColor)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(62.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically
    ) {
      MainTab.entries.forEach { tab ->
        val isSelected = tab == selectedTab
        val icon = when (tab) {
          MainTab.STATUS -> Icons.Default.Home
          MainTab.BONDS -> PersonaIcons.Group
          MainTab.ARCANA -> PersonaIcons.AutoStories
          MainTab.STATS -> Icons.Default.Star
          MainTab.MUSIC -> PersonaIcons.MusicNote
          MainTab.SYSTEM -> Icons.Default.Settings
        }
        val tint = if (isSelected) activeTintColor else palette.navInactive
        val bg = if (isSelected) Color.White.copy(alpha = 0.09f) else Color.Transparent

        Box(
          modifier = Modifier
            .weight(1f)
            .height(62.dp)
            .background(bg)
            .clickable(role = Role.Tab, onClick = { onSelectTab(tab) })
            .minimumInteractiveComponentSize()
            .testTag("nav_tab_${tab.name.lowercase()}")
        ) {
          if (isSelected && (palette.mode == PersonaThemeMode.P3 || palette.mode == PersonaThemeMode.P5)) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .align(Alignment.TopCenter)
                .background(activeTintColor)
            )
          }
          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 2.dp)
              .graphicsLayer {
                if (isSelected && palette.mode == PersonaThemeMode.P5) {
                  rotationZ = -3f
                }
              },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
          ) {
            Icon(
              imageVector = icon,
              contentDescription = tab.label,
              tint = tint,
              modifier = Modifier.size(19.dp)
            )
            Text(
              text = tab.label.uppercase(),
              style = TextStyle(
                fontFamily = when (palette.mode) {
                  PersonaThemeMode.P3 -> CosmeticaFontFamily
                  PersonaThemeMode.P5 -> LibreFranklinFontFamily
                  PersonaThemeMode.P4 -> AntonFontFamily
                },
                fontWeight = if (palette.mode == PersonaThemeMode.P4) FontWeight.Normal else FontWeight.Black,
                fontSize = 9.5.sp,
                letterSpacing = 0.2.sp,
                color = tint
              ),
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }
    }
  }
}
