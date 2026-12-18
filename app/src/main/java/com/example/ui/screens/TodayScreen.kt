package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DailyIntention
import com.example.data.GratitudeEntry
import com.example.data.IntentionCategory
import com.example.data.MoodOption
import com.example.data.TimeSlot
import com.example.data.UserPreferences
import com.example.ui.theme.LocalGratitudeExtras
import com.example.viewmodel.PromptUiState

@Composable
fun TodayScreen(
  selectedDateKey: String,
  readableDate: String,
  isToday: Boolean,
  streakCount: Int,
  currentEntry: GratitudeEntry?,
  dayIntentions: List<DailyIntention>,
  preferences: UserPreferences,
  promptState: PromptUiState,
  isSaving: Boolean,
  onShiftDate: (Int) -> Unit,
  onJumpToToday: () -> Unit,
  onSaveEntry: (MoodOption, String, String, String, String, String, Int) -> Unit,
  onGeneratePrompt: (MoodOption, Int, String) -> Unit,
  onAddIntention: (String, TimeSlot, IntentionCategory) -> Unit,
  onToggleIntention: (DailyIntention) -> Unit,
  onDeleteIntention: (String) -> Unit,
  onOpenMembership: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedMood by remember(selectedDateKey) {
    mutableStateOf(currentEntry?.moodOption() ?: MoodOption.GRATEFUL)
  }
  var gratitudeOne by remember(selectedDateKey) {
    mutableStateOf(currentEntry?.gratitudeOne.orEmpty())
  }
  var gratitudeTwo by remember(selectedDateKey) {
    mutableStateOf(currentEntry?.gratitudeTwo.orEmpty())
  }
  var gratitudeThree by remember(selectedDateKey) {
    mutableStateOf(currentEntry?.gratitudeThree.orEmpty())
  }
  var reflectionNote by remember(selectedDateKey) {
    mutableStateOf(currentEntry?.reflectionNote.orEmpty())
  }
  var promptUsed by remember(selectedDateKey) {
    mutableStateOf(currentEntry?.promptUsed.orEmpty())
  }
  var energyScore by remember(selectedDateKey) {
    mutableIntStateOf((currentEntry?.energyScore ?: 3L).toInt().coerceIn(1, 5))
  }
  var focusContext by rememberSaveable { mutableStateOf("") }
  var showAddIntentionDialog by rememberSaveable { mutableStateOf(false) }

  LaunchedEffect(currentEntry?.id, currentEntry?.updatedAt) {
    if (currentEntry != null) {
      selectedMood = currentEntry.moodOption()
      gratitudeOne = currentEntry.gratitudeOne
      gratitudeTwo = currentEntry.gratitudeTwo
      gratitudeThree = currentEntry.gratitudeThree
      reflectionNote = currentEntry.reflectionNote
      promptUsed = currentEntry.promptUsed
      energyScore = currentEntry.energyScore.toInt().coerceIn(1, 5)
    }
  }

  val extras = LocalGratitudeExtras.current

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        HeroHeaderCard(
          readableDate = readableDate,
          isToday = isToday,
          streakCount = streakCount,
          hasPlus = preferences.hasPlusAccess(),
          onShiftDate = onShiftDate,
          onJumpToToday = onJumpToToday,
          onOpenMembership = onOpenMembership,
        )
      }

      item {
        Card(
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier =
              Modifier
                .fillMaxWidth()
                .background(
                  Brush.verticalGradient(
                    listOf(
                      extras.warmGlow.copy(alpha = 0.28f),
                      MaterialTheme.colorScheme.surface,
                    )
                  )
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Surface(
                  color = MaterialTheme.colorScheme.primaryContainer,
                  shape = CircleShape,
                  modifier = Modifier.size(34.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = Icons.Rounded.AutoAwesome,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onPrimaryContainer,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
                Column {
                  Text(
                    text = "Personal Gratitude Cue",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "Tailored to your mood & recent reflections",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }

            Text(
              text = "How are you feeling right now?",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )

            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              MoodOption.entries.forEach { mood ->
                val selected = mood == selectedMood
                FilterChip(
                  selected = selected,
                  onClick = { selectedMood = mood },
                  label = { Text("${mood.emoji} ${mood.label}") },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                      selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                  modifier = Modifier.testTag("mood_chip_${mood.label.lowercase()}"),
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Energy level",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..5).forEach { score ->
                  val filled = score <= energyScore
                  Surface(
                    shape = CircleShape,
                    color =
                      if (filled) MaterialTheme.colorScheme.secondary
                      else MaterialTheme.colorScheme.surfaceVariant,
                    modifier =
                      Modifier
                        .minimumInteractiveComponentSize()
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable { energyScore = score }
                        .testTag("energy_dot_$score"),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Text(
                        text = "$score",
                        style = MaterialTheme.typography.labelMedium,
                        color =
                          if (filled) MaterialTheme.colorScheme.onSecondary
                          else MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }
              }
            }

            OutlinedTextField(
              value = focusContext,
              onValueChange = { if (it.length <= 160) focusContext = it },
              label = { Text("What's on your mind? (optional)") },
              placeholder = { Text("e.g., busy week, missing someone, fresh start...") },
              singleLine = true,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth().testTag("prompt_context_input"),
            )

            Button(
              onClick = { onGeneratePrompt(selectedMood, energyScore, focusContext) },
              enabled = promptState !is PromptUiState.Loading,
              shape = RoundedCornerShape(16.dp),
              modifier =
                Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .testTag("generate_prompt_button"),
            ) {
              if (promptState is PromptUiState.Loading) {
                CircularProgressIndicator(
                  modifier = Modifier.size(18.dp),
                  color = MaterialTheme.colorScheme.onPrimary,
                  strokeWidth = 2.dp,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text("Crafting your cue...")
              } else {
                Icon(
                  imageVector =
                    if (promptState is PromptUiState.Success) Icons.Rounded.Refresh
                    else Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  if (promptState is PromptUiState.Success) "Generate Another Cue"
                  else "Generate Personal Cue"
                )
              }
            }

            AnimatedVisibility(visible = promptState is PromptUiState.Error) {
              val errorMsg = (promptState as? PromptUiState.Error)?.message.orEmpty()
              Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = errorMsg,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                  modifier = Modifier.padding(12.dp),
                )
              }
            }

            AnimatedVisibility(visible = promptState is PromptUiState.Success) {
              val generated = (promptState as? PromptUiState.Success)?.result
              if (generated != null) {
                Surface(
                  color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                  shape = RoundedCornerShape(18.dp),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Text(
                      text = generated.mainPrompt,
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = generated.followUpQuestion,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                      text = "“${generated.affirmation}”",
                      style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                      color = MaterialTheme.colorScheme.secondary,
                    )
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      OutlinedButton(
                        onClick = { promptUsed = generated.mainPrompt },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).testTag("use_prompt_button"),
                      ) {
                        Text(
                          text = "Use in Entry",
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                      }
                      Button(
                        onClick = {
                          onAddIntention(
                            generated.suggestedIntention,
                            TimeSlot.ANYTIME,
                            generated.suggestedCategory,
                          )
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors =
                          ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                          ),
                        modifier = Modifier.weight(1f).testTag("add_suggested_intention_button"),
                      ) {
                        Text(
                          text = "+ Plan Action",
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }

      item {
        Card(
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = "Daily Gratitude Reflection",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )

            if (promptUsed.isNotBlank()) {
              Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = "Cue: $promptUsed",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f),
                  )
                  TextButton(onClick = { promptUsed = "" }) {
                    Text("Clear")
                  }
                }
              }
            }

            OutlinedTextField(
              value = gratitudeOne,
              onValueChange = { if (it.length <= 300) gratitudeOne = it },
              label = { Text("1. A moment or person I appreciate") },
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth().testTag("gratitude_one_input"),
            )
            OutlinedTextField(
              value = gratitudeTwo,
              onValueChange = { if (it.length <= 300) gratitudeTwo = it },
              label = { Text("2. Something small that brought warmth") },
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth().testTag("gratitude_two_input"),
            )
            OutlinedTextField(
              value = gratitudeThree,
              onValueChange = { if (it.length <= 300) gratitudeThree = it },
              label = { Text("3. One strength I'm grateful for in myself") },
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth().testTag("gratitude_three_input"),
            )
            OutlinedTextField(
              value = reflectionNote,
              onValueChange = { if (it.length <= 1500) reflectionNote = it },
              label = { Text("Open reflection note") },
              minLines = 3,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth().testTag("reflection_note_input"),
            )

            Button(
              onClick = {
                onSaveEntry(
                  selectedMood,
                  gratitudeOne,
                  gratitudeTwo,
                  gratitudeThree,
                  reflectionNote,
                  promptUsed,
                  energyScore,
                )
              },
              enabled = !isSaving,
              shape = RoundedCornerShape(16.dp),
              modifier =
                Modifier
                  .fillMaxWidth()
                  .height(50.dp)
                  .testTag("save_entry_button"),
            ) {
              if (isSaving) {
                CircularProgressIndicator(
                  modifier = Modifier.size(18.dp),
                  color = MaterialTheme.colorScheme.onPrimary,
                  strokeWidth = 2.dp,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Saving...")
              } else {
                Text(
                  if (currentEntry == null) "Save Reflection" else "Update Reflection"
                )
              }
            }
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "Daily Mindful Planner",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
            val completedCount = dayIntentions.count { it.completed }
            Text(
              text = "$completedCount of ${dayIntentions.size} intentions completed",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Button(
            onClick = { showAddIntentionDialog = true },
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            modifier = Modifier.testTag("add_intention_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add Plan")
          }
        }
      }

      if (dayIntentions.isEmpty()) {
        item {
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "No intentions scheduled for $readableDate yet. Tap \"Add Plan\" or generate a personal cue above to schedule one.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(18.dp),
            )
          }
        }
      } else {
        items(dayIntentions, key = { it.id }) { intention ->
          IntentionRowCard(
            intention = intention,
            onToggle = { onToggleIntention(intention) },
            onDelete = { onDeleteIntention(intention.id) },
          )
        }
      }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }
  }

  if (showAddIntentionDialog) {
    AddIntentionDialog(
      onDismiss = { showAddIntentionDialog = false },
      onConfirm = { title, slot, category ->
        onAddIntention(title, slot, category)
        showAddIntentionDialog = false
      },
    )
  }
}

@Composable
private fun HeroHeaderCard(
  readableDate: String,
  isToday: Boolean,
  streakCount: Int,
  hasPlus: Boolean,
  onShiftDate: (Int) -> Unit,
  onJumpToToday: () -> Unit,
  onOpenMembership: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(26.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Box(modifier = Modifier.fillMaxWidth().height(172.dp)) {
      Image(
        painter = painterResource(id = R.drawable.img_hero_sunrise),
        contentDescription = "Daily gratitude sunrise header",
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop,
      )
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                listOf(
                  Color.Black.copy(alpha = 0.25f),
                  Color.Black.copy(alpha = 0.58f),
                )
              )
            )
      )
      Column(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            color = Color.White.copy(alpha = 0.22f),
            shape = CircleShape,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = Color(0xFFFFD180),
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "$streakCount day streak",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
              )
            }
          }

          Surface(
            color =
              if (hasPlus) Color(0xFFE8B968)
              else Color.White.copy(alpha = 0.24f),
            shape = CircleShape,
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .clickable(onClick = onOpenMembership)
                .testTag("hero_plan_badge"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.WorkspacePremium,
                contentDescription = null,
                tint = if (hasPlus) Color(0xFF2B1C02) else Color.White,
                modifier = Modifier.size(15.dp),
              )
              Text(
                text = if (hasPlus) "Plus Active" else "Go Plus",
                style = MaterialTheme.typography.labelMedium,
                color = if (hasPlus) Color(0xFF2B1C02) else Color.White,
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = readableDate,
              style = MaterialTheme.typography.headlineMedium,
              color = Color.White,
            )
            if (!isToday) {
              Text(
                text = "Tap to return to Today",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.clickable(onClick = onJumpToToday),
              )
            } else {
              Text(
                text = "Begin gently with what matters",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.9f),
              )
            }
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = { onShiftDate(-1) },
              modifier = Modifier.testTag("prev_day_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = "Previous day",
                tint = Color.White,
              )
            }
            IconButton(
              onClick = { onShiftDate(1) },
              modifier = Modifier.testTag("next_day_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Next day",
                tint = Color.White,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun IntentionRowCard(
  intention: DailyIntention,
  onToggle: () -> Unit,
  onDelete: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (intention.completed) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
          else MaterialTheme.colorScheme.surface,
      ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth().testTag("intention_card_${intention.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(
        onClick = onToggle,
        modifier = Modifier.testTag("toggle_intention_${intention.id}"),
      ) {
        Icon(
          imageVector =
            if (intention.completed) Icons.Rounded.CheckCircle
            else Icons.Rounded.RadioButtonUnchecked,
          contentDescription = if (intention.completed) "Mark incomplete" else "Mark completed",
          tint =
            if (intention.completed) MaterialTheme.colorScheme.secondary
            else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(24.dp),
        )
      }
      Column(
        modifier = Modifier.weight(1f).padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = intention.title,
          style =
            MaterialTheme.typography.bodyLarge.copy(
              textDecoration = if (intention.completed) TextDecoration.LineThrough else null
            ),
          color =
            if (intention.completed) MaterialTheme.colorScheme.onSurfaceVariant
            else MaterialTheme.colorScheme.onSurface,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            shape = CircleShape,
          ) {
            Text(
              text = intention.timeSlot,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
            shape = CircleShape,
          ) {
            Text(
              text = intention.category,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
      }
      IconButton(
        onClick = onDelete,
        modifier = Modifier.testTag("delete_intention_${intention.id}"),
      ) {
        Icon(
          imageVector = Icons.Rounded.DeleteOutline,
          contentDescription = "Delete intention",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

@Composable
private fun AddIntentionDialog(
  onDismiss: () -> Unit,
  onConfirm: (String, TimeSlot, IntentionCategory) -> Unit,
) {
  var title by rememberSaveable { mutableStateOf("") }
  var selectedSlot by rememberSaveable { mutableStateOf(TimeSlot.MORNING) }
  var selectedCategory by rememberSaveable { mutableStateOf(IntentionCategory.MINDFULNESS) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text("Add Mindful Intention", style = MaterialTheme.typography.headlineSmall)
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = title,
          onValueChange = { if (it.length <= 200) title = it },
          label = { Text("What do you intend to nurture?") },
          placeholder = { Text("e.g., Take a 15-min walk without phone") },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("new_intention_title_input"),
        )
        Text("Time of day", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          TimeSlot.entries.forEach { slot ->
            FilterChip(
              selected = slot == selectedSlot,
              onClick = { selectedSlot = slot },
              label = { Text(slot.label) },
            )
          }
        }
        Text("Focus area", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          IntentionCategory.entries.forEach { category ->
            FilterChip(
              selected = category == selectedCategory,
              onClick = { selectedCategory = category },
              label = { Text(category.label) },
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(title, selectedSlot, selectedCategory) },
        enabled = title.trim().isNotEmpty(),
        modifier = Modifier.testTag("confirm_add_intention_button"),
      ) {
        Text("Schedule")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel")
      }
    },
  )
}
