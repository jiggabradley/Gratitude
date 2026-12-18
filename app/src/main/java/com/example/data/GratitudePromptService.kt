package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GratitudePromptService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES =
  listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
  )

class GratitudePromptService {
  private val promptSchema =
    Schema.obj(
      properties =
        mapOf(
          "mainPrompt" to
            Schema.string(
              description =
                "A warm, thoughtful, personalized daily self-gratitude writing prompt tailored to the user's mood and recent reflections (1-2 sentences)."
            ),
          "followUpQuestion" to
            Schema.string(
              description =
                "A gentle reflective follow-up question to deepen self-awareness (1 sentence)."
            ),
          "affirmation" to
            Schema.string(
              description =
                "A short, grounded first-person self-gratitude affirmation (under 15 words)."
            ),
          "suggestedIntention" to
            Schema.string(
              description =
                "One small, concrete mindful intention the user can schedule today (under 12 words)."
            ),
          "suggestedCategory" to
            Schema.enumeration(
              values = listOf("Self-Care", "Mindfulness", "Focus", "Kindness"),
              description = "Best matching planner category for the suggested intention.",
            ),
        )
    )

  private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
    Firebase.ai.generativeModel(
      modelName = modelName,
      generationConfig =
        generationConfig {
          responseMimeType = "application/json"
          responseSchema = promptSchema
          maxOutputTokens = 4096
          thinkingConfig = thinkingConfig { thinkingLevel = level }
        },
      systemInstruction =
        content {
          text(
            "You are a warm, grounded mindfulness and self-gratitude journal guide. " +
              "Offer deeply personal, encouraging, non-cliche writing cues based on the user's current mood and recent reflections. " +
              "Never sound robotic or clinical. Keep each field concise and heartfelt."
          )
        },
    )

  private val primaryModel by lazy {
    createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
  }

  private val fallbackModel by lazy {
    createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
  }

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) {
      return true
    }
    if (e is ServerException) {
      val message = e.message.orEmpty().lowercase()
      if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
        return false
      }
      return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
        TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
    }
    return false
  }

  private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) {
        throw e
      }
      Log.w(TAG, "Primary model hit transient error; falling back", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
  }

  suspend fun generatePersonalizedPrompt(
    mood: MoodOption,
    energyScore: Int,
    recentEntries: List<GratitudeEntry>,
    focusContext: String,
    timeOfDayLabel: String,
  ): GratitudePromptResult {
    val recentSummary =
      if (recentEntries.isEmpty()) {
        "No prior journal entries yet — this is a fresh start."
      } else {
        recentEntries.take(3).joinToString("\n") { entry ->
          val highlights =
            listOf(entry.gratitudeOne, entry.gratitudeTwo, entry.gratitudeThree)
              .filter { it.isNotBlank() }
              .joinToString("; ")
          "- ${entry.dateKey} (Mood: ${entry.mood}, Energy: ${entry.energyScore}/5): " +
            "Grateful for: ${highlights.ifBlank { "quiet moments" }}. " +
            if (entry.reflectionNote.isNotBlank()) "Note: ${entry.reflectionNote.take(220)}" else ""
        }
      }

    val promptText =
      buildString {
        appendLine("Time of day: $timeOfDayLabel")
        appendLine("Current mood: ${mood.label}")
        appendLine("Current energy level: $energyScore out of 5")
        if (focusContext.isNotBlank()) {
          appendLine("What is on the user's mind right now: ${focusContext.trim()}")
        }
        appendLine("Recent gratitude reflections:")
        appendLine(recentSummary)
        appendLine()
        appendLine(
          "Generate a personalized daily self-gratitude writing prompt, a gentle follow-up question, " +
            "a short self-gratitude affirmation, and one small actionable intention for today's planner."
        )
      }

    val jsonString =
      runWithFallback { model ->
        val buffer = StringBuilder()
        model.generateContentStream(promptText).collect { chunk ->
          buffer.append(chunk.text.orEmpty())
        }
        buffer.toString()
      }

    if (jsonString.isBlank()) {
      throw IllegalStateException("AI prompt generator returned an empty response.")
    }

    val json = JSONObject(jsonString)
    return GratitudePromptResult(
      mainPrompt = json.getString("mainPrompt").trim(),
      followUpQuestion = json.getString("followUpQuestion").trim(),
      affirmation = json.getString("affirmation").trim(),
      suggestedIntention = json.getString("suggestedIntention").trim(),
      suggestedCategory = IntentionCategory.fromLabel(json.optString("suggestedCategory")),
    )
  }
}
