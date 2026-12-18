package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DailyIntention
import com.example.data.GratitudeEntry
import com.example.data.IntentionCategory
import com.example.data.MoodOption
import com.example.data.UserPreferences

@Composable
fun InsightsScreen(
  entries: List<GratitudeEntry>,
  intentions: List<DailyIntention>,
  streakCount: Int,
  preferences: UserPreferences,
  onUnlockPlusClicked: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val hasPlus = preferences.hasPlusAccess()
  val completedIntentions = intentions.count { it.completed }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Mindful Insights",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text =
              if (hasPlus) "Gratitude Plus Analytics unlocked for your account"
              else "Essential summary included free • Upgrade for deep mood & planner analytics",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Free Tier Summary Metrics (Always Available)
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          MetricTile(
            icon = Icons.Rounded.LocalFireDepartment,
            label = "Streak",
            value = "$streakCount d",
            modifier = Modifier.weight(1f),
          )
          MetricTile(
            icon = Icons.Rounded.MenuBook,
            label = "Reflections",
            value = "${entries.size}",
            modifier = Modifier.weight(1f),
          )
          MetricTile(
            icon = Icons.Rounded.CheckCircle,
            label = "Plans Done",
            value = "$completedIntentions",
            modifier = Modifier.weight(1f),
          )
        }
      }

      if (!hasPlus) {
        item {
          LockedAnalyticsCard(onUnlockPlusClicked = onUnlockPlusClicked)
        }
      } else {
        item {
          EnergyTrendChartCard(entries = entries)
        }
        item {
          MoodDistributionCard(entries = entries)
        }
        item {
          CategoryMomentumCard(intentions = intentions, entries = entries)
        }
      }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }
  }
}

@Composable
private fun MetricTile(
  icon: ImageVector,
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = CircleShape,
        modifier = Modifier.size(32.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(17.dp),
          )
        }
      }
      Text(
        text = value,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun LockedAnalyticsCard(
  onUnlockPlusClicked: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(26.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth().testTag("locked_analytics_card"),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
      Box(modifier = Modifier.fillMaxWidth().height(170.dp)) {
        Image(
          painter = painterResource(id = R.drawable.img_plus_sanctuary),
          contentDescription = "Gratitude Plus Sanctuary artwork",
          modifier = Modifier.fillMaxSize(),
          contentScale = ContentScale.Crop,
        )
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  listOf(Color.Black.copy(alpha = 0.2f), Color.Black.copy(alpha = 0.72f))
                )
              )
        )
        Surface(
          color = Color.White.copy(alpha = 0.2f),
          shape = CircleShape,
          modifier = Modifier.align(Alignment.TopEnd).padding(14.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Lock,
              contentDescription = "Plus locked",
              tint = Color(0xFFFFE3B0),
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = "Plus Exclusive",
              style = MaterialTheme.typography.labelMedium,
              color = Color.White,
            )
          }
        }
        Column(
          modifier = Modifier.align(Alignment.BottomStart).padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = "Advanced Mood & Energy Analytics",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
          )
          Text(
            text = "See how your daily gratitude shapes energy, focus, and emotional balance.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.88f),
          )
        }
      }

      Column(
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        AnalyticsPreviewItem("14-Day Energy & Mood Trajectory Curve")
        AnalyticsPreviewItem("Emotional Landscape Distribution Breakdown")
        AnalyticsPreviewItem("Mindful Planner Completion by Category")
        AnalyticsPreviewItem("Reflection Depth & Gratitude Density Score")

        Spacer(modifier = Modifier.height(4.dp))

        Button(
          onClick = onUnlockPlusClicked,
          shape = RoundedCornerShape(16.dp),
          modifier =
            Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("unlock_analytics_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.WorkspacePremium,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text("Unlock Advanced Analytics with Plus")
        }
        Spacer(modifier = Modifier.height(10.dp))
      }
    }
  }
}

@Composable
private fun AnalyticsPreviewItem(text: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Icon(
      imageVector = Icons.Rounded.AutoGraph,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(18.dp),
    )
    Text(
      text = text,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun EnergyTrendChartCard(entries: List<GratitudeEntry>) {
  val chartEntries = entries.sortedBy { it.dateKey }.takeLast(10)
  val primaryColor = MaterialTheme.colorScheme.primary
  val secondaryColor = MaterialTheme.colorScheme.secondary
  val gridColor = MaterialTheme.colorScheme.outlineVariant

  Card(
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth().testTag("plus_energy_chart_card"),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "Energy Trajectory",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "Recent ${chartEntries.size} logged reflection days (1–5)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        val avgEnergy =
          if (entries.isEmpty()) 0.0
          else entries.map { it.energyScore }.average()
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer,
          shape = CircleShape,
        ) {
          Text(
            text = "Avg ${String.format(java.util.Locale.US, "%.1f", avgEnergy)}/5",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
      }

      if (chartEntries.size < 2) {
        Text(
          text = "Log at least 2 daily reflections to render your continuous energy curve.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else {
        Canvas(modifier = Modifier.fillMaxWidth().height(150.dp)) {
          val w = size.width
          val h = size.height
          val padX = 18.dp.toPx()
          val padY = 16.dp.toPx()
          val usableW = (w - padX * 2).coerceAtLeast(1f)
          val usableH = (h - padY * 2).coerceAtLeast(1f)

          // Horizontal guide lines for 1..5
          for (level in 1..5) {
            val y = padY + usableH * (1f - (level - 1) / 4f)
            drawLine(
              color = gridColor.copy(alpha = 0.6f),
              start = Offset(padX, y),
              end = Offset(w - padX, y),
              strokeWidth = 1.dp.toPx(),
            )
          }

          val points =
            chartEntries.mapIndexed { idx, entry ->
              val x =
                padX + usableW * (idx.toFloat() / (chartEntries.size - 1).coerceAtLeast(1))
              val norm = ((entry.energyScore - 1L).coerceIn(0L, 4L) / 4f)
              val y = padY + usableH * (1f - norm)
              Offset(x, y)
            }

          val linePath = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 1 until points.size) {
              val prev = points[i - 1]
              val curr = points[i]
              val midX = (prev.x + curr.x) / 2f
              cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
            }
          }

          val areaPath = Path().apply {
            addPath(linePath)
            lineTo(points.last().x, h - padY)
            lineTo(points.first().x, h - padY)
            close()
          }

          drawPath(
            path = areaPath,
            brush =
              Brush.verticalGradient(
                listOf(primaryColor.copy(alpha = 0.28f), primaryColor.copy(alpha = 0.02f))
              ),
          )
          drawPath(
            path = linePath,
            color = primaryColor,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
          )
          points.forEach { pt ->
            drawCircle(color = secondaryColor, radius = 5.dp.toPx(), center = pt)
            drawCircle(color = Color.White, radius = 2.2.dp.toPx(), center = pt)
          }
        }
      }
    }
  }
}

@Composable
private fun MoodDistributionCard(entries: List<GratitudeEntry>) {
  val total = entries.size.coerceAtLeast(1)
  val counts = MoodOption.entries.associateWith { mood -> entries.count { it.mood == mood.label } }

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
        text = "Emotional Landscape",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      MoodOption.entries.forEach { mood ->
        val count = counts[mood] ?: 0
        val ratio = if (entries.isEmpty()) 0f else count.toFloat() / total.toFloat()
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "${mood.emoji} ${mood.label}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "$count (${(ratio * 100).toInt()}%)",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          LinearProgressIndicator(
            progress = { ratio },
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
          )
        }
      }
    }
  }
}

@Composable
private fun CategoryMomentumCard(
  intentions: List<DailyIntention>,
  entries: List<GratitudeEntry>,
) {
  val avgGratitudeItems =
    if (entries.isEmpty()) 0.0
    else entries.map { it.filledGratitudeCount() }.average()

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
        text = "Planner & Reflection Depth",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text =
          "Averaging ${String.format(java.util.Locale.US, "%.1f", avgGratitudeItems)} gratitude highlights per entry.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      IntentionCategory.entries.forEach { cat ->
        val catItems = intentions.filter { it.category == cat.label }
        val done = catItems.count { it.completed }
        val ratio = if (catItems.isEmpty()) 0f else done.toFloat() / catItems.size.toFloat()
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = cat.label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(100.dp),
          )
          LinearProgressIndicator(
            progress = { ratio },
            color = MaterialTheme.colorScheme.secondary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.weight(1f).height(8.dp).clip(CircleShape),
          )
          Text(
            text = "$done/${catItems.size}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}
