package com.example.data

import android.content.Context

class AppPreferences(context: Context) {
  private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  var allowDuplicateArcana: Boolean
    get() = prefs.getBoolean(KEY_ALLOW_DUPLICATE_ARCANA, false)
    set(value) {
      prefs.edit().putBoolean(KEY_ALLOW_DUPLICATE_ARCANA, value).apply()
    }

  var afterSchoolStartMinutes: Int
    get() = prefs.getInt(KEY_AFTER_SCHOOL_START_MIN, DEFAULT_AFTER_SCHOOL_START_MIN)
      .coerceIn(MIN_AFTER_SCHOOL_START_MIN, MAX_AFTER_SCHOOL_START_MIN)
    set(value) {
      val clamped = value.coerceIn(MIN_AFTER_SCHOOL_START_MIN, MAX_AFTER_SCHOOL_START_MIN)
      prefs.edit().putInt(KEY_AFTER_SCHOOL_START_MIN, clamped).apply()
    }

  var lastDayTransitionDateKey: String?
    get() = prefs.getString(KEY_LAST_DAY_TRANSITION_DATE, null)
    set(value) {
      prefs.edit().putString(KEY_LAST_DAY_TRANSITION_DATE, value).apply()
    }

  var lastMidnightOverlayDateKey: String?
    get() = prefs.getString(KEY_LAST_MIDNIGHT_DATE, null)
    set(value) {
      prefs.edit().putString(KEY_LAST_MIDNIGHT_DATE, value).apply()
    }

  var customDeadlinesJson: String
    get() = prefs.getString(KEY_CUSTOM_DEADLINES, "[]") ?: "[]"
    set(value) {
      prefs.edit().putString(KEY_CUSTOM_DEADLINES, value).apply()
    }

  var developerSettingsEnabled: Boolean
    get() = prefs.getBoolean(KEY_DEVELOPER_SETTINGS_ENABLED, false)
    set(value) {
      prefs.edit().putBoolean(KEY_DEVELOPER_SETTINGS_ENABLED, value).apply()
    }

  var simulatedHourOverride: Int
    get() = prefs.getInt(KEY_SIMULATED_HOUR_OVERRIDE, -1).coerceIn(-1, 23)
    set(value) {
      prefs.edit().putInt(KEY_SIMULATED_HOUR_OVERRIDE, value.coerceIn(-1, 23)).apply()
    }

  var forceDayTransitionOnResume: Boolean
    get() = prefs.getBoolean(KEY_FORCE_DAY_TRANSITION_ON_RESUME, false)
    set(value) {
      prefs.edit().putBoolean(KEY_FORCE_DAY_TRANSITION_ON_RESUME, value).apply()
    }

  var p4WeatherOverrideKey: String
    get() = prefs.getString(KEY_P4_WEATHER_OVERRIDE, "auto") ?: "auto"
    set(value) {
      prefs.edit().putString(KEY_P4_WEATHER_OVERRIDE, value).apply()
    }

  var crtScanlinesEnabled: Boolean
    get() = prefs.getBoolean(KEY_CRT_SCANLINES_ENABLED, false)
    set(value) {
      prefs.edit().putBoolean(KEY_CRT_SCANLINES_ENABLED, value).apply()
    }

  var ostCatalogCacheJson: String
    get() = prefs.getString(KEY_OST_CATALOG_CACHE, "{}") ?: "{}"
    set(value) {
      prefs.edit().putString(KEY_OST_CATALOG_CACHE, value).apply()
    }

  var customOstTracksJson: String
    get() = prefs.getString(KEY_CUSTOM_OST_TRACKS, "[]") ?: "[]"
    set(value) {
      prefs.edit().putString(KEY_CUSTOM_OST_TRACKS, value).apply()
    }

  var khinsiderSelectedAlbumsJson: String
    get() = prefs.getString(KEY_KHINSIDER_SELECTED_ALBUMS, "{}") ?: "{}"
    set(value) {
      prefs.edit().putString(KEY_KHINSIDER_SELECTED_ALBUMS, value).apply()
    }

  var khinsiderResolvedStreamsJson: String
    get() = prefs.getString(KEY_KHINSIDER_RESOLVED_STREAMS, "{}") ?: "{}"
    set(value) {
      prefs.edit().putString(KEY_KHINSIDER_RESOLVED_STREAMS, value).apply()
    }

  var backgroundAudioEnabled: Boolean
    get() = prefs.getBoolean(KEY_BACKGROUND_AUDIO_ENABLED, true)
    set(value) {
      prefs.edit().putBoolean(KEY_BACKGROUND_AUDIO_ENABLED, value).apply()
    }

  var offlineOstRecordsJson: String
    get() = prefs.getString(KEY_OFFLINE_OST_RECORDS, "[]") ?: "[]"
    set(value) {
      prefs.edit().putString(KEY_OFFLINE_OST_RECORDS, value).apply()
    }

  var customPlaylistsJson: String
    get() = prefs.getString(KEY_CUSTOM_PLAYLISTS, "[]") ?: "[]"
    set(value) {
      prefs.edit().putString(KEY_CUSTOM_PLAYLISTS, value).apply()
    }

  companion object {
    private const val PREFS_NAME = "slink_ui_prefs"
    private const val KEY_ALLOW_DUPLICATE_ARCANA = "allow_duplicate_arcana"
    private const val KEY_AFTER_SCHOOL_START_MIN = "after_school_start_minutes"
    private const val KEY_LAST_DAY_TRANSITION_DATE = "last_day_transition_date_key"
    private const val KEY_LAST_MIDNIGHT_DATE = "last_midnight_overlay_date_key"
    private const val KEY_CUSTOM_DEADLINES = "custom_calendar_deadlines_json"
    private const val KEY_DEVELOPER_SETTINGS_ENABLED = "developer_settings_enabled"
    private const val KEY_SIMULATED_HOUR_OVERRIDE = "simulated_hour_override"
    private const val KEY_FORCE_DAY_TRANSITION_ON_RESUME = "force_day_transition_on_resume"
    private const val KEY_P4_WEATHER_OVERRIDE = "p4_weather_override_key"
    private const val KEY_CRT_SCANLINES_ENABLED = "crt_scanlines_enabled"
    private const val KEY_OST_CATALOG_CACHE = "ost_catalog_cache_json"
    private const val KEY_CUSTOM_OST_TRACKS = "custom_ost_tracks_json"
    private const val KEY_KHINSIDER_SELECTED_ALBUMS = "khinsider_selected_albums_json"
    private const val KEY_KHINSIDER_RESOLVED_STREAMS = "khinsider_resolved_streams_json"
    private const val KEY_BACKGROUND_AUDIO_ENABLED = "background_audio_enabled"
    private const val KEY_OFFLINE_OST_RECORDS = "offline_ost_records_json"
    private const val KEY_CUSTOM_PLAYLISTS = "custom_playlists_json"

    const val DEFAULT_AFTER_SCHOOL_START_MIN = 13 * 60 // 1:00 PM
    const val MIN_AFTER_SCHOOL_START_MIN = 13 * 60     // 1:00 PM
    const val MAX_AFTER_SCHOOL_START_MIN = 16 * 60 + 45 // 4:45 PM
  }
}
