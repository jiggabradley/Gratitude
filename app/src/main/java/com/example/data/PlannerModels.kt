package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class MoodOption(val label: String, val emoji: String) {
  RADIANT("Radiant", "✨"),
  GRATEFUL("Grateful", "🌿"),
  CALM("Calm", "☁️"),
  HOPEFUL("Hopeful", "🌤️"),
  REFLECTIVE("Reflective", "🪷"),
  STRESSED("Stressed", "🌊");

  companion object {
    fun fromLabel(raw: String?): MoodOption =
      entries.firstOrNull { it.label == raw } ?: GRATEFUL
  }
}

enum class TimeSlot(val label: String) {
  MORNING("Morning"),
  AFTERNOON("Afternoon"),
  EVENING("Evening"),
  ANYTIME("Anytime");

  companion object {
    fun fromLabel(raw: String?): TimeSlot =
      entries.firstOrNull { it.label == raw } ?: MORNING
  }
}

enum class IntentionCategory(val label: String) {
  SELF_CARE("Self-Care"),
  MINDFULNESS("Mindfulness"),
  FOCUS("Focus"),
  KINDNESS("Kindness");

  companion object {
    fun fromLabel(raw: String?): IntentionCategory =
      entries.firstOrNull { it.label == raw } ?: MINDFULNESS
  }
}

enum class PlanTier(val id: String, val displayName: String, val priceLabel: String) {
  FREE("FREE", "Free Essential", "$0 / forever"),
  PLUS_MONTHLY("PLUS_MONTHLY", "Gratitude Plus Monthly", "$4.99 / month"),
  PLUS_YEARLY("PLUS_YEARLY", "Gratitude Plus Annual", "$35.99 / year");

  companion object {
    fun fromId(raw: String?): PlanTier = entries.firstOrNull { it.id == raw } ?: FREE
  }
}

enum class SubscriptionStatus(val id: String, val displayLabel: String) {
  FREE("FREE", "Free Plan"),
  TRIAL("TRIAL", "7-Day Free Trial"),
  ACTIVE("ACTIVE", "Active"),
  CANCELLED("CANCELLED", "Cancels at Period End");

  companion object {
    fun fromId(raw: String?): SubscriptionStatus =
      entries.firstOrNull { it.id == raw } ?: FREE
  }
}

@Keep
@IgnoreExtraProperties
data class GratitudeEntry(
  @DocumentId val id: String = "",
  val userId: String = "",
  val dateKey: String = "",
  val mood: String = MoodOption.GRATEFUL.label,
  val gratitudeOne: String = "",
  val gratitudeTwo: String = "",
  val gratitudeThree: String = "",
  val reflectionNote: String = "",
  val promptUsed: String = "",
  val energyScore: Long = 3L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun moodOption(): MoodOption = MoodOption.fromLabel(mood)

  fun filledGratitudeCount(): Int =
    listOf(gratitudeOne, gratitudeTwo, gratitudeThree).count { it.isNotBlank() }
}

@Keep
@IgnoreExtraProperties
data class DailyIntention(
  @DocumentId val id: String = "",
  val userId: String = "",
  val dateKey: String = "",
  val title: String = "",
  val timeSlot: String = TimeSlot.MORNING.label,
  val category: String = IntentionCategory.MINDFULNESS.label,
  val completed: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun timeSlotEnum(): TimeSlot = TimeSlot.fromLabel(timeSlot)

  fun categoryEnum(): IntentionCategory = IntentionCategory.fromLabel(category)
}

@Keep
@IgnoreExtraProperties
data class UserPreferences(
  @DocumentId val id: String = "",
  val userId: String = "",
  val planTier: String = PlanTier.FREE.id,
  val subscriptionStatus: String = SubscriptionStatus.FREE.id,
  val selectedThemeId: String = "morning_linen",
  val autoRenew: Boolean = false,
  val billingCycleNote: String = "Basic planner & Morning Linen theme included",
  val dailyReminderLabel: String = "08:30 AM",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun planTierEnum(): PlanTier = PlanTier.fromId(planTier)

  fun statusEnum(): SubscriptionStatus = SubscriptionStatus.fromId(subscriptionStatus)

  fun hasPlusAccess(): Boolean {
    val tier = planTierEnum()
    val status = statusEnum()
    return (tier == PlanTier.PLUS_MONTHLY || tier == PlanTier.PLUS_YEARLY) &&
      (status == SubscriptionStatus.TRIAL ||
        status == SubscriptionStatus.ACTIVE ||
        status == SubscriptionStatus.CANCELLED)
  }
}

data class GratitudePromptResult(
  val mainPrompt: String,
  val followUpQuestion: String,
  val affirmation: String,
  val suggestedIntention: String,
  val suggestedCategory: IntentionCategory,
)
