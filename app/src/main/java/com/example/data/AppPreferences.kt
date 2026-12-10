package com.example.data

import android.content.Context

class AppPreferences(context: Context) {
  private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  var allowDuplicateArcana: Boolean
    get() = prefs.getBoolean(KEY_ALLOW_DUPLICATE_ARCANA, false)
    set(value) {
      prefs.edit().putBoolean(KEY_ALLOW_DUPLICATE_ARCANA, value).apply()
    }

  private companion object {
    const val PREFS_NAME = "slink_ui_prefs"
    const val KEY_ALLOW_DUPLICATE_ARCANA = "allow_duplicate_arcana"
  }
}
