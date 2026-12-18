package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PlanTier
import com.example.data.SubscriptionStatus
import com.example.data.UserPreferences
import com.example.ui.theme.AppTheme
import com.example.ui.theme.colorSchemeForTheme

@Composable
fun MembershipScreen(
  preferences: UserPreferences,
  userEmail: String?,
  onSelectTheme: (AppTheme) -> Unit,
  onStartTrial: (PlanTier) -> Unit,
  onSubscribePlan: (PlanTier) -> Unit,
  onCancelAutoRenew: () -> Unit,
  onResumeAutoRenew: () -> Unit,
  onSignOut: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedBillingTier by rememberSaveable {
    mutableStateOf(
      if (preferences.planTierEnum() == PlanTier.PLUS_MONTHLY) PlanTier.PLUS_MONTHLY
      else PlanTier.PLUS_YEARLY
    )
  }
  var showDowngradeDialog by rememberSaveable { mutableStateOf(false) }

  val hasPlus = preferences.hasPlusAccess()
  val activeTheme = AppTheme.fromId(preferences.selectedThemeId)
  val status = preferences.statusEnum()
  val currentTier = preferences.planTierEnum()

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Themes & Membership",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Customize your sanctuary atmosphere and manage your subscription plan.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // 1. Studio Themes Section
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Palette,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "Studio Themes",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
          }

          AppTheme.entries.forEach { theme ->
            val locked = theme.isPlusOnly && !hasPlus
            val selected = theme == activeTheme
            ThemeOptionCard(
              theme = theme,
              isSelected = selected,
              isLocked = locked,
              onClick = { onSelectTheme(theme) },
            )
          }
        }
      }

      // 2. Current Subscription Status Card
      item {
        Card(
          shape = RoundedCornerShape(26.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(modifier = Modifier.fillMaxWidth().height(145.dp)) {
              Image(
                painter = painterResource(id = R.drawable.img_plus_sanctuary),
                contentDescription = "Gratitude Plus sanctuary card",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
              )
              Box(
                modifier =
                  Modifier
                    .fillMaxSize()
                    .background(
                      Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.72f))
                      )
                    )
              )
              Column(
                modifier = Modifier.align(Alignment.BottomStart).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Surface(
                  color =
                    if (hasPlus) Color(0xFFE8B968)
                    else Color.White.copy(alpha = 0.22f),
                  shape = CircleShape,
                ) {
                  Text(
                    text = status.displayLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (hasPlus) Color(0xFF2B1C02) else Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                  )
                }
                Text(
                  text = currentTier.displayName,
                  style = MaterialTheme.typography.headlineSmall,
                  color = Color.White,
                )
                Text(
                  text = preferences.billingCycleNote,
                  style = MaterialTheme.typography.bodySmall,
                  color = Color.White.copy(alpha = 0.88f),
                )
              }
            }

            Column(
              modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Text(
                text = "Compare Plans",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )

              PlanComparisonBlock()

              SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                  selected = selectedBillingTier == PlanTier.PLUS_MONTHLY,
                  onClick = { selectedBillingTier = PlanTier.PLUS_MONTHLY },
                  shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                  modifier = Modifier.testTag("billing_monthly_segment"),
                ) {
                  Text("Monthly $4.99")
                }
                SegmentedButton(
                  selected = selectedBillingTier == PlanTier.PLUS_YEARLY,
                  onClick = { selectedBillingTier = PlanTier.PLUS_YEARLY },
                  shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                  modifier = Modifier.testTag("billing_yearly_segment"),
                ) {
                  Text("Annual $35.99 (-40%)")
                }
              }

              if (!hasPlus) {
                Button(
                  onClick = { onStartTrial(selectedBillingTier) },
                  shape = RoundedCornerShape(16.dp),
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .height(50.dp)
                      .testTag("start_trial_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text("Start 7-Day Free Trial")
                }

                OutlinedButton(
                  onClick = { onSubscribePlan(selectedBillingTier) },
                  shape = RoundedCornerShape(16.dp),
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .height(48.dp)
                      .testTag("subscribe_plus_button"),
                ) {
                  Text("Subscribe Now (${selectedBillingTier.priceLabel})")
                }
              } else {
                if (selectedBillingTier != currentTier) {
                  Button(
                    onClick = { onSubscribePlan(selectedBillingTier) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                  ) {
                    Text("Switch to ${selectedBillingTier.displayName}")
                  }
                }

                if (status == SubscriptionStatus.CANCELLED) {
                  Button(
                    onClick = onResumeAutoRenew,
                    shape = RoundedCornerShape(16.dp),
                    modifier =
                      Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("restore_plan_button"),
                  ) {
                    Text("Resume Auto-Renewal")
                  }
                } else {
                  OutlinedButton(
                    onClick = onCancelAutoRenew,
                    shape = RoundedCornerShape(16.dp),
                    modifier =
                      Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("cancel_subscription_button"),
                  ) {
                    Text("Cancel Auto-Renewal")
                  }
                }

                TextButton(
                  onClick = { showDowngradeDialog = true },
                  modifier = Modifier.align(Alignment.CenterHorizontally).testTag("downgrade_free_button"),
                ) {
                  Text(
                    text = "Revert to Free Essential Immediately",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              Text(
                text =
                  "Subscription status syncs directly to your cloud account. Downgrading to Free preserves your gratitude journal and resets exclusive themes to Morning Linen.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(6.dp))
            }
          }
        }
      }

      // 3. Account & Sign Out
      item {
        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Signed in account",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = userEmail ?: "Google Account",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            OutlinedButton(
              onClick = onSignOut,
              shape = RoundedCornerShape(14.dp),
              colors =
                ButtonDefaults.outlinedButtonColors(
                  contentColor = MaterialTheme.colorScheme.error
                ),
              modifier = Modifier.testTag("sign_out_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Logout,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Sign out")
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }
  }

  if (showDowngradeDialog) {
    AlertDialog(
      onDismissRequest = { showDowngradeDialog = false },
      title = { Text("Revert to Free Essential?", style = MaterialTheme.typography.headlineSmall) },
      text = {
        Text(
          "Your gratitude entries and daily planner remain yours forever. Exclusive Plus themes and advanced analytics will lock until you re-subscribe."
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showDowngradeDialog = false
            onSubscribePlan(PlanTier.FREE)
          }
        ) {
          Text("Revert to Free")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDowngradeDialog = false }) {
          Text("Keep Plus")
        }
      },
    )
  }
}

@Composable
private fun ThemeOptionCard(
  theme: AppTheme,
  isSelected: Boolean,
  isLocked: Boolean,
  onClick: () -> Unit,
) {
  val previewScheme = colorSchemeForTheme(theme)
  Card(
    shape = RoundedCornerShape(20.dp),
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
          else MaterialTheme.colorScheme.surface
      ),
    border =
      BorderStroke(
        width = if (isSelected) 2.dp else 1.dp,
        color =
          if (isSelected) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.outlineVariant,
      ),
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .clickable(onClick = onClick)
        .testTag("theme_card_${theme.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Live Swatch Trio
      Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
        SwatchDot(previewScheme.background, previewScheme.outline)
        SwatchDot(previewScheme.primary, previewScheme.surface)
        SwatchDot(previewScheme.secondary, previewScheme.surface)
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = theme.displayName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Surface(
            color =
              if (theme.isPlusOnly) MaterialTheme.colorScheme.secondaryContainer
              else MaterialTheme.colorScheme.surfaceVariant,
            shape = CircleShape,
          ) {
            Text(
              text = if (theme.isPlusOnly) "Plus" else "Free",
              style = MaterialTheme.typography.labelSmall,
              color =
                if (theme.isPlusOnly) MaterialTheme.colorScheme.onSecondaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
        }
        Text(
          text = theme.subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      if (isSelected) {
        Icon(
          imageVector = Icons.Rounded.CheckCircle,
          contentDescription = "Active theme",
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(24.dp),
        )
      } else if (isLocked) {
        Icon(
          imageVector = Icons.Rounded.Lock,
          contentDescription = "Plus required",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

@Composable
private fun SwatchDot(fill: Color, border: Color) {
  Surface(
    color = fill,
    shape = CircleShape,
    border = BorderStroke(1.5.dp, border),
    modifier = Modifier.size(24.dp),
  ) {}
}

@Composable
private fun PlanComparisonBlock() {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    ComparisonRow("Daily gratitude journal & mindful planner", free = true, plus = true)
    ComparisonRow("Personalized AI gratitude writing cues", free = true, plus = true)
    ComparisonRow("Morning Linen signature theme", free = true, plus = true)
    ComparisonRow("Advanced mood, energy & category analytics", free = false, plus = true)
    ComparisonRow("Exclusive Golden Hour, Botanical & Midnight themes", free = false, plus = true)
  }
}

@Composable
private fun ComparisonRow(label: String, free: Boolean, plus: Boolean) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f),
    )
    Text(
      text = if (free) "Free" else "—",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.width(38.dp),
    )
    Surface(
      color =
        if (plus) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceVariant,
      shape = CircleShape,
    ) {
      Text(
        text = "Plus",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
      )
    }
  }
}
