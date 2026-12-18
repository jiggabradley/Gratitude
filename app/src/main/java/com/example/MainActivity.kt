package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.GratitudePromptService
import com.example.data.PlannerRepository
import com.example.data.UserPreferences
import com.example.firebase.configureAppCheck
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.signOutUser
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.MembershipScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.AppTheme
import com.example.ui.theme.GratitudeTheme
import com.example.viewmodel.PlannerViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

enum class PlannerTab(
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
) {
  TODAY(R.string.nav_today, Icons.Rounded.Today, Icons.Outlined.Today, "tab_today"),
  JOURNAL(
    R.string.nav_journal,
    Icons.Rounded.AutoStories,
    Icons.Outlined.AutoStories,
    "tab_journal",
  ),
  INSIGHTS(
    R.string.nav_insights,
    Icons.Rounded.Insights,
    Icons.Outlined.Insights,
    "tab_insights",
  ),
  MEMBERSHIP(
    R.string.nav_membership,
    Icons.Rounded.WorkspacePremium,
    Icons.Outlined.WorkspacePremium,
    "tab_membership",
  ),
}

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
  val listener = FirebaseAuth.AuthStateListener { auth -> trySend(auth.currentUser) }
  addAuthStateListener(listener)
  awaitClose { removeAuthStateListener(listener) }
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Configure Firebase App Check with launch intent before UI or ViewModels
    configureAppCheck(this, intent)

    enableEdgeToEdge()
    setContent { AppRoot() }
  }
}

@Composable
fun AppRoot(auth: FirebaseAuth = Firebase.auth) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember { CredentialManager.create(context) }
  val currentUser by
    auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

  var autoSignInChecked by remember { mutableStateOf(auth.currentUser != null) }

  LaunchedEffect(Unit) {
    if (auth.currentUser == null) {
      attemptAutoSignIn(
        context = context,
        credentialManager = credentialManager,
        onAuthSuccess = { autoSignInChecked = true },
        onUnauthenticated = { autoSignInChecked = true },
        scope = scope,
      )
    } else {
      autoSignInChecked = true
    }
  }

  val user = currentUser
  if (user == null) {
    GratitudeTheme(appTheme = AppTheme.MORNING_LINEN) {
      if (!autoSignInChecked) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
          Box(contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        }
      } else {
        AuthScreen(onAuthSuccess = { autoSignInChecked = true })
      }
    }
  } else {
    val uid = user.uid
    key(uid) {
      AuthenticatedPlannerShell(
        currentUserId = uid,
        userEmail = user.email,
        onSignOut = {
          signOutUser(credentialManager = credentialManager, scope = scope)
        },
      )
    }
  }
}

@Composable
private fun AuthenticatedPlannerShell(
  currentUserId: String,
  userEmail: String?,
  onSignOut: () -> Unit,
) {
  val viewModel: PlannerViewModel =
    viewModel(
      key = currentUserId,
      factory =
        viewModelFactory {
          initializer {
            val app = checkNotNull(this[APPLICATION_KEY]) {
              "APPLICATION_KEY missing from CreationExtras"
            }
            val databaseId = app.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(databaseId)
            PlannerViewModel(
              repository = PlannerRepository(db),
              promptService = GratitudePromptService(),
              currentUserId = currentUserId,
            )
          }
        },
    )

  val entriesState by viewModel.entriesState.collectAsStateWithLifecycle()
  val intentionsState by viewModel.intentionsState.collectAsStateWithLifecycle()
  val preferencesState by viewModel.preferencesState.collectAsStateWithLifecycle()
  val promptState by viewModel.promptState.collectAsStateWithLifecycle()
  val selectedDateKey by viewModel.selectedDateKey.collectAsStateWithLifecycle()
  val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
  val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()

  val preferences =
    (preferencesState as? UiState.Success)?.data ?: UserPreferences(userId = currentUserId)
  val activeTheme =
    if (preferences.hasPlusAccess()) AppTheme.fromId(preferences.selectedThemeId)
    else AppTheme.MORNING_LINEN

  val entries = (entriesState as? UiState.Success)?.data.orEmpty()
  val intentions = (intentionsState as? UiState.Success)?.data.orEmpty()

  var currentTab by rememberSaveable { mutableStateOf(PlannerTab.TODAY) }
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(statusMessage) {
    val msg = statusMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearStatusMessage()
    }
  }

  DisposableEffect(entriesState, intentionsState, preferencesState) {
    onDispose {}
  }

  BackHandler(enabled = currentTab != PlannerTab.TODAY) {
    currentTab = PlannerTab.TODAY
  }

  GratitudeTheme(appTheme = activeTheme) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useNavigationRail = maxWidth >= 600.dp

      Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
          if (!useNavigationRail) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              windowInsets = WindowInsets.navigationBars,
            ) {
              PlannerTab.entries.forEach { tab ->
                val selected = tab == currentTab
                NavigationBarItem(
                  selected = selected,
                  onClick = { currentTab = tab },
                  icon = {
                    Icon(
                      imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                      contentDescription = stringResource(tab.labelRes),
                    )
                  },
                  label = { Text(stringResource(tab.labelRes)) },
                  modifier = Modifier.testTag(tab.testTag),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          if (useNavigationRail) {
            NavigationRail(
              containerColor = MaterialTheme.colorScheme.surface,
              modifier = Modifier.fillMaxHeight(),
            ) {
              PlannerTab.entries.forEach { tab ->
                val selected = tab == currentTab
                NavigationRailItem(
                  selected = selected,
                  onClick = { currentTab = tab },
                  icon = {
                    Icon(
                      imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                      contentDescription = stringResource(tab.labelRes),
                    )
                  },
                  label = { Text(stringResource(tab.labelRes)) },
                  modifier = Modifier.testTag(tab.testTag),
                )
              }
            }
          }

          Box(modifier = Modifier.weight(1f).fillMaxSize()) {
            when (currentTab) {
              PlannerTab.TODAY -> {
                val currentEntry = entries.firstOrNull { it.dateKey == selectedDateKey }
                val dayIntentions = intentions.filter { it.dateKey == selectedDateKey }
                TodayScreen(
                  selectedDateKey = selectedDateKey,
                  readableDate = viewModel.formatReadableDate(selectedDateKey),
                  isToday = selectedDateKey == viewModel.todayDateKey,
                  streakCount = viewModel.calculateStreak(entries),
                  currentEntry = currentEntry,
                  dayIntentions = dayIntentions,
                  preferences = preferences,
                  promptState = promptState,
                  isSaving = isSaving,
                  onShiftDate = { viewModel.shiftSelectedDate(it) },
                  onJumpToToday = { viewModel.selectDate(viewModel.todayDateKey) },
                  onSaveEntry = { mood, g1, g2, g3, note, prompt, energy ->
                    viewModel.saveEntry(
                      dateKey = selectedDateKey,
                      mood = mood,
                      gratitudeOne = g1,
                      gratitudeTwo = g2,
                      gratitudeThree = g3,
                      reflectionNote = note,
                      promptUsed = prompt,
                      energyScore = energy,
                    )
                  },
                  onGeneratePrompt = { mood, energy, focus ->
                    viewModel.generatePersonalizedPrompt(mood, energy, focus)
                  },
                  onAddIntention = { title, slot, category ->
                    viewModel.addIntention(selectedDateKey, title, slot, category)
                  },
                  onToggleIntention = { viewModel.toggleIntention(it) },
                  onDeleteIntention = { viewModel.deleteIntention(it) },
                  onOpenMembership = { currentTab = PlannerTab.MEMBERSHIP },
                )
              }

              PlannerTab.JOURNAL -> {
                JournalScreen(
                  entries = entries,
                  formatReadableDate = { viewModel.formatReadableDate(it) },
                  onEditEntry = { dateKey ->
                    viewModel.selectDate(dateKey)
                    currentTab = PlannerTab.TODAY
                  },
                  onDeleteEntry = { viewModel.deleteEntry(it) },
                  onStartTodayEntry = {
                    viewModel.selectDate(viewModel.todayDateKey)
                    currentTab = PlannerTab.TODAY
                  },
                )
              }

              PlannerTab.INSIGHTS -> {
                InsightsScreen(
                  entries = entries,
                  intentions = intentions,
                  streakCount = viewModel.calculateStreak(entries),
                  preferences = preferences,
                  onUnlockPlusClicked = { currentTab = PlannerTab.MEMBERSHIP },
                )
              }

              PlannerTab.MEMBERSHIP -> {
                MembershipScreen(
                  preferences = preferences,
                  userEmail = userEmail,
                  onSelectTheme = { theme ->
                    viewModel.selectTheme(
                      theme = theme,
                      currentPrefs = preferences,
                      onRequiresPlus = {
                        viewModel.showStatusMessage(
                          "${theme.displayName} is exclusive to Gratitude Plus. Start your 7-day free trial below!"
                        )
                      },
                    )
                  },
                  onStartTrial = { tier -> viewModel.startPlusTrial(tier, preferences) },
                  onSubscribePlan = { tier -> viewModel.subscribeToPlan(tier, preferences) },
                  onCancelAutoRenew = { viewModel.cancelAutoRenew(preferences) },
                  onResumeAutoRenew = { viewModel.resumeAutoRenew(preferences) },
                  onSignOut = onSignOut,
                )
              }
            }
          }
        }
      }
    }
  }
}
