package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.ui.theme.AppTheme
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

class PlannerRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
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

  fun observeEntries(userId: String): Flow<List<GratitudeEntry>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch for entries stream." }
    val path = "users/$uid/entries"
    emitAll(
      db.collection("users")
        .document(uid)
        .collection("entries")
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(
              GratitudeEntry::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedByDescending { it.dateKey }
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  fun observeIntentions(userId: String): Flow<List<DailyIntention>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch for intentions stream." }
    val path = "users/$uid/intentions"
    emitAll(
      db.collection("users")
        .document(uid)
        .collection("intentions")
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(
              DailyIntention::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedBy { it.completed }
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  fun observePreferences(userId: String): Flow<UserPreferences> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch for preferences stream." }
    val docRef = db.collection("users").document(uid).collection("settings").document("preferences")
    val path = docRef.path
    emitAll(
      docRef
        .snapshots()
        .map { snapshot ->
          if (snapshot.exists()) {
            snapshot.toObject(
              UserPreferences::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            ) ?: UserPreferences(id = "preferences", userId = uid)
          } else {
            UserPreferences(id = "preferences", userId = uid)
          }
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.GET, path)
          }
          throw error
        }
    )
  }

  suspend fun saveEntry(
    dateKey: String,
    mood: MoodOption,
    gratitudeOne: String,
    gratitudeTwo: String,
    gratitudeThree: String,
    reflectionNote: String,
    promptUsed: String,
    energyScore: Int,
  ): Result<Unit> {
    var docPath = "users/unauthenticated/entries/$dateKey"
    return try {
      val uid = requireUserId()
      require(dateKey.matches(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$"))) {
        "Date key must be YYYY-MM-DD"
      }
      val g1 = gratitudeOne.trim().take(300)
      val g2 = gratitudeTwo.trim().take(300)
      val g3 = gratitudeThree.trim().take(300)
      val note = reflectionNote.trim().take(1500)
      val prompt = promptUsed.trim().take(400)
      val boundedEnergy = energyScore.coerceIn(1, 5)

      val docRef = db.collection("users").document(uid).collection("entries").document(dateKey)
      docPath = docRef.path
      val existing = docRef.get().await()
      if (existing.exists()) {
        docRef
          .update(
            mapOf(
              "mood" to mood.label,
              "gratitudeOne" to g1,
              "gratitudeTwo" to g2,
              "gratitudeThree" to g3,
              "reflectionNote" to note,
              "promptUsed" to prompt,
              "energyScore" to boundedEnergy,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      } else {
        docRef
          .set(
            mapOf(
              "userId" to uid,
              "dateKey" to dateKey,
              "mood" to mood.label,
              "gratitudeOne" to g1,
              "gratitudeTwo" to g2,
              "gratitudeThree" to g3,
              "reflectionNote" to note,
              "promptUsed" to prompt,
              "energyScore" to boundedEnergy,
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteEntry(entryId: String): Result<Unit> {
    var docPath = "users/unauthenticated/entries/$entryId"
    return try {
      val uid = requireUserId()
      require(entryId.isNotBlank()) { "Entry ID must not be blank" }
      val docRef = db.collection("users").document(uid).collection("entries").document(entryId)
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

  suspend fun addIntention(
    dateKey: String,
    title: String,
    timeSlot: TimeSlot,
    category: IntentionCategory,
  ): Result<Unit> {
    var docPath = "users/unauthenticated/intentions"
    return try {
      val uid = requireUserId()
      require(dateKey.matches(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$"))) {
        "Date key must be YYYY-MM-DD"
      }
      val cleanTitle = title.trim().take(200)
      require(cleanTitle.isNotEmpty()) { "Intention title cannot be empty" }

      val docRef = db.collection("users").document(uid).collection("intentions").document()
      docPath = docRef.path
      docRef
        .set(
          mapOf(
            "userId" to uid,
            "dateKey" to dateKey,
            "title" to cleanTitle,
            "timeSlot" to timeSlot.label,
            "category" to category.label,
            "completed" to false,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun toggleIntention(intentionId: String, completed: Boolean): Result<Unit> {
    var docPath = "users/unauthenticated/intentions/$intentionId"
    return try {
      val uid = requireUserId()
      require(intentionId.isNotBlank()) { "Intention ID must not be blank" }
      val docRef =
        db.collection("users").document(uid).collection("intentions").document(intentionId)
      docPath = docRef.path
      docRef
        .update(
          mapOf(
            "completed" to completed,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteIntention(intentionId: String): Result<Unit> {
    var docPath = "users/unauthenticated/intentions/$intentionId"
    return try {
      val uid = requireUserId()
      require(intentionId.isNotBlank()) { "Intention ID must not be blank" }
      val docRef =
        db.collection("users").document(uid).collection("intentions").document(intentionId)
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

  suspend fun updateSubscription(
    planTier: PlanTier,
    status: SubscriptionStatus,
    autoRenew: Boolean,
    billingCycleNote: String,
    selectedTheme: AppTheme,
  ): Result<Unit> {
    var docPath = "users/unauthenticated/settings/preferences"
    return try {
      val uid = requireUserId()
      val isPaid =
        (planTier == PlanTier.PLUS_MONTHLY || planTier == PlanTier.PLUS_YEARLY) &&
          (status == SubscriptionStatus.TRIAL ||
            status == SubscriptionStatus.ACTIVE ||
            status == SubscriptionStatus.CANCELLED)
      val safeTheme =
        if (isPaid) selectedTheme else AppTheme.MORNING_LINEN

      val docRef =
        db.collection("users").document(uid).collection("settings").document("preferences")
      docPath = docRef.path
      val existing = docRef.get().await()
      val cleanNote = billingCycleNote.trim().take(160)
      if (existing.exists()) {
        docRef
          .update(
            mapOf(
              "planTier" to planTier.id,
              "subscriptionStatus" to status.id,
              "selectedThemeId" to safeTheme.id,
              "autoRenew" to autoRenew,
              "billingCycleNote" to cleanNote,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      } else {
        docRef
          .set(
            mapOf(
              "userId" to uid,
              "planTier" to planTier.id,
              "subscriptionStatus" to status.id,
              "selectedThemeId" to safeTheme.id,
              "autoRenew" to autoRenew,
              "billingCycleNote" to cleanNote,
              "dailyReminderLabel" to "08:30 AM",
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateSelectedTheme(
    theme: AppTheme,
    currentPreferences: UserPreferences,
  ): Result<Unit> {
    var docPath = "users/unauthenticated/settings/preferences"
    return try {
      val uid = requireUserId()
      if (theme.isPlusOnly && !currentPreferences.hasPlusAccess()) {
        return Result.failure(
          IllegalStateException("Gratitude Plus subscription required for ${theme.displayName}.")
        )
      }
      val docRef =
        db.collection("users").document(uid).collection("settings").document("preferences")
      docPath = docRef.path
      val existing = docRef.get().await()
      if (existing.exists()) {
        docRef
          .update(
            mapOf(
              "selectedThemeId" to theme.id,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      } else {
        docRef
          .set(
            mapOf(
              "userId" to uid,
              "planTier" to PlanTier.FREE.id,
              "subscriptionStatus" to SubscriptionStatus.FREE.id,
              "selectedThemeId" to AppTheme.MORNING_LINEN.id,
              "autoRenew" to false,
              "billingCycleNote" to "Basic planner & Morning Linen theme included",
              "dailyReminderLabel" to "08:30 AM",
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }
}
