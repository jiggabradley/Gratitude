package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GratitudeEntry
import com.example.data.MoodOption

@Composable
fun JournalScreen(
  entries: List<GratitudeEntry>,
  formatReadableDate: (String) -> String,
  onEditEntry: (String) -> Unit,
  onDeleteEntry: (String) -> Unit,
  onStartTodayEntry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedMoodFilter by rememberSaveable { mutableStateOf<String?>(null) }

  val filteredEntries =
    entries.filter { entry ->
      val matchesMood = selectedMoodFilter == null || entry.mood == selectedMoodFilter
      val q = searchQuery.trim().lowercase()
      val matchesQuery =
        q.isEmpty() ||
          entry.gratitudeOne.lowercase().contains(q) ||
          entry.gratitudeTwo.lowercase().contains(q) ||
          entry.gratitudeThree.lowercase().contains(q) ||
          entry.reflectionNote.lowercase().contains(q) ||
          entry.dateKey.contains(q)
      matchesMood && matchesQuery
    }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Gratitude Archive",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "${entries.size} saved reflections across your mindful journey",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (entries.isNotEmpty()) {
        item {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            leadingIcon = {
              Icon(imageVector = Icons.Rounded.Search, contentDescription = "Search journal")
            },
            placeholder = { Text("Search gratitude notes or dates...") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().testTag("journal_search_input"),
          )
        }

        item {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilterChip(
              selected = selectedMoodFilter == null,
              onClick = { selectedMoodFilter = null },
              label = { Text("All Moods") },
            )
            MoodOption.entries.forEach { mood ->
              FilterChip(
                selected = selectedMoodFilter == mood.label,
                onClick = {
                  selectedMoodFilter = if (selectedMoodFilter == mood.label) null else mood.label
                },
                label = { Text("${mood.emoji} ${mood.label}") },
              )
            }
          }
        }
      }

      if (filteredEntries.isEmpty()) {
        item {
          Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(22.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Image(
                painter = painterResource(id = R.drawable.img_empty_journal),
                contentDescription = "Open gratitude journal illustration",
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(18.dp)),
                contentScale = ContentScale.Crop,
              )
              Text(
                text =
                  if (entries.isEmpty()) "Your gratitude pages await"
                  else "No reflections match this filter",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text =
                  if (entries.isEmpty())
                    "Capture three small moments of appreciation today to build your personal archive."
                  else "Try clearing your search or selecting All Moods.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              if (entries.isEmpty()) {
                Button(
                  onClick = onStartTodayEntry,
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier.testTag("empty_journal_start_button"),
                ) {
                  Text("Write Today's Entry")
                }
              }
            }
          }
        }
      } else {
        items(filteredEntries, key = { it.id }) { entry ->
          JournalEntryCard(
            entry = entry,
            readableDate = formatReadableDate(entry.dateKey),
            onEdit = { onEditEntry(entry.dateKey) },
            onDelete = { onDeleteEntry(entry.id) },
          )
        }
      }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }
  }
}

@Composable
private fun JournalEntryCard(
  entry: GratitudeEntry,
  readableDate: String,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val mood = entry.moodOption()
  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth().testTag("journal_entry_${entry.id}"),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = readableDate,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer,
              shape = CircleShape,
            ) {
              Text(
                text = "${mood.emoji} ${mood.label}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer,
              shape = CircleShape,
            ) {
              Text(
                text = "Energy ${entry.energyScore}/5",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
        }

        Row {
          IconButton(onClick = onEdit) {
            Icon(
              imageVector = Icons.Rounded.EditNote,
              contentDescription = "Edit entry",
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          IconButton(onClick = onDelete) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = "Delete entry",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      if (entry.promptUsed.isNotBlank()) {
        Text(
          text = "Cue: ${entry.promptUsed}",
          style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
          color = MaterialTheme.colorScheme.primary,
        )
      }

      val items =
        listOf(entry.gratitudeOne, entry.gratitudeTwo, entry.gratitudeThree)
          .filter { it.isNotBlank() }
      items.forEachIndexed { idx, line ->
        Text(
          text = "${idx + 1}. $line",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      if (entry.reflectionNote.isNotBlank()) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = entry.reflectionNote,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(12.dp),
          )
        }
      }
    }
  }
}
