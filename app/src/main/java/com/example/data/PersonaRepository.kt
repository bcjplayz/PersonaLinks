package com.example.data

import android.content.Context
import com.example.R
import com.example.model.ARCANAS
import com.example.model.PersonaThemeMode
import com.example.model.SocialLink
import com.example.model.SocialStat
import com.example.model.SocialStatsCatalog
import com.example.model.UserSettings
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class PersonaRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
  }

  fun observeUserSettings(userId: String): Flow<UserSettings?> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch." }
    val path = "users/$uid"
    emitAll(
      db.collection("users").document(uid)
        .snapshots()
        .map { snap ->
          if (snap.exists()) {
            snap.toObject(UserSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          } else {
            null
          }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val ex = firestoreError ?: (error as? Exception)
          if (ex != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(ex, OperationType.GET, path)
          }
          throw error
        }
    )
  }

  fun observeSocialLinks(userId: String): Flow<List<SocialLink>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch." }
    val path = "users/$uid/social_links"
    emitAll(
      db.collection("users").document(uid).collection("social_links")
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(SocialLink::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val ex = firestoreError ?: (error as? Exception)
          if (ex != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(ex, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  fun observeSocialStats(userId: String): Flow<List<SocialStat>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch." }
    val path = "users/$uid/social_stats"
    emitAll(
      db.collection("users").document(uid).collection("social_stats")
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(SocialStat::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val ex = firestoreError ?: (error as? Exception)
          if (ex != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(ex, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun saveTheme(userId: String, theme: PersonaThemeMode): Result<Unit> {
    var docPath = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      val docRef = db.collection("users").document(uid)
      docPath = docRef.path
      val snap = docRef.get().await()
      if (snap.exists()) {
        docRef.update(
          mapOf(
            "theme" to theme.key,
            "updatedAt" to FieldValue.serverTimestamp()
          )
        ).await()
      } else {
        docRef.set(
          mapOf(
            "userId" to uid,
            "theme" to theme.key,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun addSocialLink(
    userId: String,
    name: String,
    role: String,
    arcana: String,
    rank: Int,
    description: String
  ): Result<String> {
    var docPath = "users/$userId/social_links"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      val cleanName = name.trim().take(80)
      require(cleanName.isNotEmpty()) { "Name must not be blank" }
      val cleanRole = role.trim().ifEmpty { "Companion" }.take(80)
      val cleanArcana = sanitizeArcana(arcana)
      val cleanRank = rank.coerceIn(1, 10).toLong()
      val cleanDesc = description.trim().take(500)
      val initialNote = "You formed the $cleanArcana bond with $cleanName.".take(500)

      val docRef = db.collection("users").document(uid).collection("social_links").document()
      docPath = docRef.path
      docRef.set(
        mapOf(
          "userId" to uid,
          "name" to cleanName,
          "role" to cleanRole,
          "arcana" to cleanArcana,
          "rank" to cleanRank,
          "description" to cleanDesc,
          "latestEventNote" to initialNote,
          "reversed" to false,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp()
        )
      ).await()
      Result.success(docRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateSocialLink(
    userId: String,
    linkId: String,
    name: String,
    role: String,
    arcana: String,
    rank: Int,
    description: String,
    latestEventNote: String
  ): Result<Unit> {
    var docPath = "users/$userId/social_links/$linkId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      require(linkId.isNotBlank()) { "Link ID must not be blank" }
      val cleanName = name.trim().take(80)
      require(cleanName.isNotEmpty()) { "Name must not be blank" }
      val cleanRole = role.trim().ifEmpty { "Companion" }.take(80)
      val cleanArcana = sanitizeArcana(arcana)
      val cleanRank = rank.coerceIn(1, 10).toLong()
      val cleanDesc = description.trim().take(500)
      val cleanNote = latestEventNote.trim().take(500)

      val docRef = db.collection("users").document(uid).collection("social_links").document(linkId)
      docPath = docRef.path
      docRef.update(
        mapOf(
          "name" to cleanName,
          "role" to cleanRole,
          "arcana" to cleanArcana,
          "rank" to cleanRank,
          "description" to cleanDesc,
          "latestEventNote" to cleanNote,
          "updatedAt" to FieldValue.serverTimestamp()
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun rankUpSocialLink(
    userId: String,
    linkId: String,
    newRank: Int,
    latestEventNote: String
  ): Result<Unit> {
    var docPath = "users/$userId/social_links/$linkId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      require(linkId.isNotBlank()) { "Link ID must not be blank" }
      require(newRank in 1..10) { "Rank must be between 1 and 10" }
      val docRef = db.collection("users").document(uid).collection("social_links").document(linkId)
      docPath = docRef.path
      val currentSnap = docRef.get().await()
      val existingRank = currentSnap.getLong("rank") ?: 1L
      val existingReversed = currentSnap.getBoolean("reversed") ?: false
      require(!existingReversed) { "Cannot rank up while this Social Link is reversed." }
      require(existingRank < 10L || newRank == 10) { "Social Link is already at MAX rank (10)." }
      docRef.update(
        mapOf(
          "rank" to newRank.coerceIn(1, 10).toLong(),
          "latestEventNote" to latestEventNote.trim().take(500),
          "updatedAt" to FieldValue.serverTimestamp()
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun setSocialLinkReversed(
    userId: String,
    linkId: String,
    reversed: Boolean,
    latestEventNote: String
  ): Result<Unit> {
    var docPath = "users/$userId/social_links/$linkId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      require(linkId.isNotBlank()) { "Link ID must not be blank" }
      val docRef = db.collection("users").document(uid).collection("social_links").document(linkId)
      docPath = docRef.path
      docRef.update(
        mapOf(
          "reversed" to reversed,
          "latestEventNote" to latestEventNote.trim().take(500),
          "updatedAt" to FieldValue.serverTimestamp()
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteSocialLink(userId: String, linkId: String): Result<Unit> {
    var docPath = "users/$userId/social_links/$linkId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      require(linkId.isNotBlank()) { "Link ID must not be blank" }
      val docRef = db.collection("users").document(uid).collection("social_links").document(linkId)
      docPath = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  suspend fun upsertSocialStat(
    userId: String,
    theme: PersonaThemeMode,
    statName: String,
    rank: Int,
    points: Int
  ): Result<Unit> {
    val statId = "${theme.key}_${statName.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")}"
    var docPath = "users/$userId/social_stats/$statId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      val docRef = db.collection("users").document(uid).collection("social_stats").document(statId)
      docPath = docRef.path
      val snap = docRef.get().await()
      val clampedRank = rank.coerceIn(1, 6).toLong()
      val clampedPoints = points.coerceIn(0, 5).toLong()
      if (snap.exists()) {
        docRef.update(
          mapOf(
            "rank" to clampedRank,
            "points" to clampedPoints,
            "updatedAt" to FieldValue.serverTimestamp()
          )
        ).await()
      } else {
        docRef.set(
          mapOf(
            "userId" to uid,
            "themeKey" to theme.key,
            "statName" to statName.take(30),
            "rank" to clampedRank,
            "points" to clampedPoints,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun resetAllUserData(userId: String): Result<Unit> {
    val basePath = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      val userDoc = db.collection("users").document(uid)
      val linksSnap = userDoc.collection("social_links").get().await()
      val statsSnap = userDoc.collection("social_stats").get().await()

      val batch = db.batch()
      linksSnap.documents.forEach { batch.delete(it.reference) }
      statsSnap.documents.forEach { batch.delete(it.reference) }
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, basePath)
      Result.failure(e)
    }
  }

  fun buildBackupJson(
    theme: PersonaThemeMode,
    links: List<SocialLink>,
    stats: List<SocialStat>
  ): String {
    val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
      timeZone = TimeZone.getTimeZone("UTC")
    }
    val root = JSONObject().apply {
      put("app", "PersonaTracker")
      put("version", "5.0")
      put("exportDate", isoFormat.format(Date()))
      put("theme", theme.key)

      val linksArr = JSONArray()
      links.forEach { link ->
        linksArr.put(
          JSONObject().apply {
            put("name", link.name)
            put("role", link.role)
            put("arcana", link.arcana)
            put("rank", link.rankInt)
            put("description", link.description)
            put("latestEventNote", link.latestEventNote)
            put("reversed", link.reversed)
          }
        )
      }
      put("confidants", linksArr)

      val statsMap = stats.associateBy { "${it.themeKey}_${it.statName}" }
      val statsRoot = JSONObject()
      PersonaThemeMode.entries.forEach { tMode ->
        val themeObj = JSONObject()
        SocialStatsCatalog.definitionsFor(tMode).forEach { def ->
          val st = statsMap["${tMode.key}_${def.name}"]
          themeObj.put(
            def.name,
            JSONObject().apply {
              put("rank", (st?.rankInt ?: 1).coerceIn(1, def.maxRank))
              put("points", (st?.pointsInt ?: 0).coerceIn(0, def.pointsPerRank))
            }
          )
        }
        statsRoot.put(tMode.key, themeObj)
      }
      put("statsData", statsRoot)
    }
    return root.toString(2)
  }

  suspend fun importBackupJson(userId: String, jsonText: String): Result<PersonaThemeMode> {
    val basePath = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      val root = JSONObject(jsonText)
      val importedTheme = PersonaThemeMode.fromKey(root.optString("theme", "p3"))

      val linksArray = root.optJSONArray("confidants") ?: root.optJSONArray("links") ?: JSONArray()
      val statsObj = root.optJSONObject("statsData") ?: root.optJSONObject("stats")

      // Clear existing and batch import cleanly
      val userDoc = db.collection("users").document(uid)
      val existingLinks = userDoc.collection("social_links").get().await()
      val existingStats = userDoc.collection("social_stats").get().await()

      val batch = db.batch()
      existingLinks.documents.forEach { batch.delete(it.reference) }
      existingStats.documents.forEach { batch.delete(it.reference) }

      val userSnap = userDoc.get().await()
      if (userSnap.exists()) {
        batch.update(
          userDoc,
          mapOf("theme" to importedTheme.key, "updatedAt" to FieldValue.serverTimestamp())
        )
      } else {
        batch.set(
          userDoc,
          mapOf(
            "userId" to uid,
            "theme" to importedTheme.key,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
          )
        )
      }

      for (i in 0 until linksArray.length()) {
        val obj = linksArray.optJSONObject(i) ?: continue
        val rawName = obj.optString("name", "").trim().take(80)
        if (rawName.isEmpty()) continue
        val rawRole = obj.optString("role", "Companion").trim().ifEmpty { "Companion" }.take(80)
        val rawArcana = sanitizeArcana(obj.optString("arcana", "Fool"))
        val rawRank = obj.optInt("rank", 1).coerceIn(1, 10).toLong()
        val rawDesc = obj.optString("description", "").trim().take(500)
        val rawNote = obj.optString(
          "latestEventNote",
          "You formed the $rawArcana bond with $rawName."
        ).trim().take(500)
        val rawReversed = obj.optBoolean("reversed", false)

        val newDoc = userDoc.collection("social_links").document()
        batch.set(
          newDoc,
          mapOf(
            "userId" to uid,
            "name" to rawName,
            "role" to rawRole,
            "arcana" to rawArcana,
            "rank" to rawRank,
            "description" to rawDesc,
            "latestEventNote" to rawNote,
            "reversed" to rawReversed,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
          )
        )
      }

      if (statsObj != null) {
        PersonaThemeMode.entries.forEach { tMode ->
          val themeStats = statsObj.optJSONObject(tMode.key) ?: return@forEach
          SocialStatsCatalog.definitionsFor(tMode).forEach { def ->
            val statObj = themeStats.optJSONObject(def.name) ?: return@forEach
            val r = statObj.optInt("rank", 1).coerceIn(1, def.maxRank).toLong()
            val p = statObj.optInt("points", 0).coerceIn(0, def.pointsPerRank).toLong()
            val statId = "${tMode.key}_${def.name}"
            val statRef = userDoc.collection("social_stats").document(statId)
            batch.set(
              statRef,
              mapOf(
                "userId" to uid,
                "themeKey" to tMode.key,
                "statName" to def.name,
                "rank" to r,
                "points" to p,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
              )
            )
          }
        }
      }

      batch.commit().await()
      Result.success(importedTheme)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, basePath)
      Result.failure(e)
    }
  }

  private fun sanitizeArcana(raw: String): String {
    val trimmed = raw.trim()
    return ARCANAS.firstOrNull { it.name.equals(trimmed, ignoreCase = true) }?.name ?: "Fool"
  }
}
