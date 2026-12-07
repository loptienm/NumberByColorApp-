package com.example.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ProfileSummaryCounts
import com.example.engine.ProfileExportEngine
import com.example.model.ChallengeMode
import com.example.model.CustomEducationLevel
import com.example.model.CustomQuestion
import com.example.model.KidProfile
import com.example.model.PictureTemplate
import com.example.model.PracticeTopic
import com.example.ui.theme.BlossomTint
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.IndigoDeep
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.SkyTint
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SlateMuted

enum class SettingsRoute(val titleRes: Int) {
  ROOT(R.string.settings_title),
  PROFILE(R.string.settings_nav_profile),
  ADMIN_MENU(R.string.settings_nav_admin),
  ADMIN_PLAYERS(R.string.settings_nav_players),
  EDUCATION_LEVELS(R.string.settings_nav_levels),
  CUSTOM_QUESTIONS(R.string.settings_nav_questions),
  CUSTOM_PAGES(R.string.settings_nav_pages);

  fun parentRoute(): SettingsRoute? =
    when (this) {
      ROOT -> null
      PROFILE, ADMIN_MENU -> ROOT
      ADMIN_PLAYERS, EDUCATION_LEVELS, CUSTOM_QUESTIONS, CUSTOM_PAGES -> ADMIN_MENU
    }
}

@Composable
fun SettingsScreen(
  profile: KidProfile,
  canRemoveKid: Boolean,
  onSave: (name: String, avatar: String, mode: ChallengeMode, customLevelId: String?) -> Unit,
  onAddAnotherKid: () -> Unit,
  onRemoveKid: () -> Unit,
  onBack: () -> Unit,
  initialRoute: SettingsRoute = SettingsRoute.ROOT,
  routeNonce: Int = 0,
  directProfileBackToExit: Boolean = false,
  profileStatsLabel: String = "",
  profiles: List<KidProfile> = listOf(profile),
  onSaveMix: ((name: String, avatar: String, isOff: Boolean, selectedModes: Set<ChallengeMode>, selectedTopics: Set<PracticeTopic>, customLevelIds: Set<String>) -> Unit)? = null,
  onSaveMixById: ((profileId: String, name: String, avatar: String, isOff: Boolean, selectedModes: Set<ChallengeMode>, selectedTopics: Set<PracticeTopic>, customLevelIds: Set<String>) -> Unit)? = null,
  onAddPlayerInAdmin: ((onCreated: (String) -> Unit) -> Unit)? = null,
  onRemovePlayerById: ((String) -> Unit)? = null,
  onToggleSoundById: ((String) -> Unit)? = null,
  onLoadProfileSummary: (suspend (String) -> ProfileSummaryCounts)? = null,
  onSaveProfileDraftAndAddKid: ((name: String, avatar: String, mode: ChallengeMode, customLevelId: String?) -> Unit)? = null,
  onSaveProfileMixDraftAndAddKid: ((name: String, avatar: String, isOff: Boolean, selectedModes: Set<ChallengeMode>, selectedTopics: Set<PracticeTopic>, customLevelIds: Set<String>) -> Unit)? = null,
  onShareProfileJson: ((name: String, avatar: String, mode: ChallengeMode, customLevelId: String?) -> Unit)? = null,
  onShareProfileMixJson: ((name: String, avatar: String, isOff: Boolean, selectedModes: Set<ChallengeMode>, selectedTopics: Set<PracticeTopic>, customLevelIds: Set<String>) -> Unit)? = null,
  onShareProfileMixJsonById: ((profileId: String, name: String, avatar: String, isOff: Boolean, selectedModes: Set<ChallengeMode>, selectedTopics: Set<PracticeTopic>, customLevelIds: Set<String>) -> Unit)? = null,
  onSaveProfileJsonToUri: ((uri: Uri, name: String, avatar: String, mode: ChallengeMode, customLevelId: String?) -> Unit)? = null,
  onSaveProfileMixJsonToUri: ((uri: Uri, name: String, avatar: String, isOff: Boolean, selectedModes: Set<ChallengeMode>, selectedTopics: Set<PracticeTopic>, customLevelIds: Set<String>) -> Unit)? = null,
  onSaveProfileMixJsonToUriById: ((profileId: String, uri: Uri, name: String, avatar: String, isOff: Boolean, selectedModes: Set<ChallengeMode>, selectedTopics: Set<PracticeTopic>, customLevelIds: Set<String>) -> Unit)? = null,
  onImportProfileFromUri: ((uri: Uri) -> Unit)? = null,
  syncState: SyncSettingsUiState = SyncSettingsUiState(),
  publishableTemplates: List<PictureTemplate> = emptyList(),
  syncedTemplates: List<PictureTemplate> = emptyList(),
  onSyncNow: (String) -> Unit = {},
  onSaveSyncSettings: (syncUrl: String, wifiOnlyAutoSync: Boolean) -> Unit = { _, _ -> },
  onSetupAdminPin: (String) -> Boolean = { false },
  onVerifyAdminPin: (String) -> Boolean = { false },
  onLockAdmin: () -> Unit = {},
  onResetAdminPin: () -> Unit = {},
  onSaveGitHubPublishConfig: (tokenInput: String?, publishFolder: String) -> Unit = { _, _ -> },
  onClearGitHubToken: () -> Unit = {},
  onPublishTemplate: (template: PictureTemplate, syncUrl: String, folder: String) -> Unit = { _, _, _ -> },
  onPublishAll: (templates: List<PictureTemplate>, syncUrl: String, folder: String) -> Unit = { _, _, _ -> },
  onPushAllLocalToGitHub: ((syncUrl: String, folder: String) -> Unit)? = null,
  customQuestions: List<CustomQuestion> = emptyList(),
  onSaveCustomQuestion: (question: CustomQuestion, editingExisting: CustomQuestion?) -> Unit = { _, _ -> },
  onDeleteCustomQuestion: (String) -> Unit = {},
  onPublishQuestion: (question: CustomQuestion, syncUrl: String, folder: String) -> Unit = { _, _, _ -> },
  onPublishAllQuestions: (questions: List<CustomQuestion>, syncUrl: String, folder: String) -> Unit = { _, _, _ -> },
  customLevels: List<CustomEducationLevel> = emptyList(),
  onSaveCustomLevel: (level: CustomEducationLevel, editingExisting: CustomEducationLevel?) -> Unit = { _, _ -> },
  onDeleteCustomLevel: (String) -> Unit = {},
  onPublishLevel: (level: CustomEducationLevel, syncUrl: String, folder: String) -> Unit = { _, _, _ -> },
  onPublishAllLevels: (levels: List<CustomEducationLevel>, syncUrl: String, folder: String) -> Unit = { _, _, _ -> },
  onToggleSound: () -> Unit = {},
) {
  var currentRoute by rememberSaveable { mutableStateOf(initialRoute) }

  LaunchedEffect(routeNonce) {
    if (routeNonce > 0) {
      currentRoute = initialRoute
    }
  }

  fun handleBack() {
    if (directProfileBackToExit && currentRoute == SettingsRoute.PROFILE) {
      onBack()
      return
    }
    val parent = currentRoute.parentRoute()
    if (parent != null) {
      currentRoute = parent
    } else {
      onBack()
    }
  }

  BackHandler { handleBack() }

  // Basic unlocked active profile draft
  var name by remember(profile.id, profile.name) { mutableStateOf(profile.name) }
  var selectedAvatar by remember(profile.id, profile.avatar) { mutableStateOf(profile.avatar) }

  val activeLevelName =
    remember(profile, customLevels) {
      profile.levelSummaryLabel(customLevels)
    }

  // PIN-gated Admin Player Settings state (defaults to currently active profile)
  val allProfiles = remember(profiles, profile) { profiles.ifEmpty { listOf(profile) } }
  var selectedAdminPlayerId by rememberSaveable(profile.id) { mutableStateOf(profile.id) }
  val selectedAdminPlayer =
    remember(allProfiles, selectedAdminPlayerId, profile) {
      allProfiles.firstOrNull { it.id == selectedAdminPlayerId } ?: profile
    }
  LaunchedEffect(allProfiles, selectedAdminPlayerId) {
    if (allProfiles.none { it.id == selectedAdminPlayerId }) {
      selectedAdminPlayerId = (allProfiles.firstOrNull { it.id == profile.id } ?: allProfiles.first()).id
    }
  }

  var adminPlayerName by remember(selectedAdminPlayer.id, selectedAdminPlayer.name) {
    mutableStateOf(selectedAdminPlayer.name)
  }
  var adminPlayerAvatar by remember(selectedAdminPlayer.id, selectedAdminPlayer.avatar) {
    mutableStateOf(selectedAdminPlayer.avatar)
  }
  var adminChallengeOff by remember(selectedAdminPlayer.id, selectedAdminPlayer.challengeMode) {
    mutableStateOf(selectedAdminPlayer.isChallengeOff)
  }
  var adminSelectedModes by remember(
    selectedAdminPlayer.id,
    selectedAdminPlayer.selectedModes,
    selectedAdminPlayer.challengeMode,
  ) {
    mutableStateOf(selectedAdminPlayer.effectiveModes)
  }
  var adminSelectedTopics by remember(selectedAdminPlayer.id, selectedAdminPlayer.selectedTopics) {
    mutableStateOf(selectedAdminPlayer.effectiveTopics)
  }
  var adminSelectedCustomLevelIds by remember(
    selectedAdminPlayer.id,
    selectedAdminPlayer.customLevelIds,
    selectedAdminPlayer.customLevelId,
  ) {
    mutableStateOf(selectedAdminPlayer.effectiveCustomLevelIds)
  }

  val adminDraftProfile =
    remember(
      selectedAdminPlayer,
      adminPlayerName,
      adminPlayerAvatar,
      adminChallengeOff,
      adminSelectedModes,
      adminSelectedTopics,
      adminSelectedCustomLevelIds,
    ) {
      val effModes = if (adminChallengeOff) emptySet() else adminSelectedModes
      val effTopics = if (adminChallengeOff) emptySet() else adminSelectedTopics
      val effCustomIds = if (adminChallengeOff) emptySet() else adminSelectedCustomLevelIds
      val primaryMode =
        when {
          adminChallengeOff -> ChallengeMode.OFF
          effModes.isNotEmpty() -> effModes.first()
          else -> ChallengeMode.PRE_K
        }
      selectedAdminPlayer.copy(
        name = adminPlayerName.trim().ifBlank { selectedAdminPlayer.name },
        avatar = adminPlayerAvatar,
        challengeMode = primaryMode,
        customLevelId = effCustomIds.firstOrNull(),
        selectedModes = effModes,
        selectedTopics = effTopics,
        customLevelIds = effCustomIds,
      )
    }

  val adminLevelName =
    remember(adminDraftProfile, customLevels) {
      adminDraftProfile.levelSummaryLabel(customLevels)
    }

  val saveProfileFileLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { destUri ->
      if (destUri != null) {
        if (currentRoute == SettingsRoute.ADMIN_PLAYERS && onSaveProfileMixJsonToUriById != null) {
          onSaveProfileMixJsonToUriById(
            selectedAdminPlayer.id,
            destUri,
            adminPlayerName,
            adminPlayerAvatar,
            adminChallengeOff,
            adminSelectedModes,
            adminSelectedTopics,
            adminSelectedCustomLevelIds,
          )
        } else if (onSaveProfileMixJsonToUri != null) {
          onSaveProfileMixJsonToUri(
            destUri,
            name,
            selectedAvatar,
            profile.isChallengeOff,
            profile.effectiveModes,
            profile.effectiveTopics,
            profile.effectiveCustomLevelIds,
          )
        } else {
          onSaveProfileJsonToUri?.invoke(
            destUri,
            name,
            selectedAvatar,
            profile.challengeMode,
            profile.customLevelId,
          )
        }
      }
    }

  val importProfileFileLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.OpenDocument(),
    ) { sourceUri ->
      if (sourceUri != null) {
        onImportProfileFromUri?.invoke(sourceUri)
      }
    }

  var syncUrl by remember(syncState.sourceUrl) { mutableStateOf(syncState.sourceUrl) }
  var wifiOnlyAutoSync by remember(syncState.wifiOnlyAutoSync) { mutableStateOf(syncState.wifiOnlyAutoSync) }
  var patInput by remember { mutableStateOf("") }
  val fixedPublishFolder = syncState.publishFolder.ifBlank { "pages" }
  var showChangePinDialog by remember { mutableStateOf(false) }
  var showQuestionEditor by remember { mutableStateOf(false) }
  var editingQuestion by remember { mutableStateOf<CustomQuestion?>(null) }
  var showLevelEditor by remember { mutableStateOf(false) }
  var editingLevel by remember { mutableStateOf<CustomEducationLevel?>(null) }

  fun persistPendingConfig() {
    onSaveSyncSettings(syncUrl, wifiOnlyAutoSync)
    if (syncState.isAdminUnlocked) {
      onSaveGitHubPublishConfig(patInput.ifBlank { null }, fixedPublishFolder)
      if (patInput.isNotBlank()) patInput = ""
    }
  }

  val headerSubtitle =
    if (currentRoute == SettingsRoute.ADMIN_PLAYERS) {
      "$adminPlayerAvatar ${adminPlayerName.ifBlank { selectedAdminPlayer.name }} • $adminLevelName"
    } else {
      "$selectedAvatar ${name.ifBlank { profile.name }} • $activeLevelName"
    }

  Box(modifier = Modifier.fillMaxSize()) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .background(Brush.linearGradient(colors = listOf(SkyTint, BlossomTint)))
          .testTag("settings_screen"),
    ) {
    Surface(color = Color.White.copy(alpha = 0.90f), shadowElevation = 3.dp) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        IconButton(
          onClick = ::handleBack,
          modifier = Modifier.size(48.dp).testTag("settings_back_button"),
          colors =
            IconButtonDefaults.iconButtonColors(
              containerColor = IndigoContainer,
              contentColor = IndigoPrimary,
            ),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.back_to_pictures),
          )
        }

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(currentRoute.titleRes),
            style = MaterialTheme.typography.headlineSmall,
            color = IndigoDeep,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = headerSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = IndigoPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Button(
          onClick = {
            persistPendingConfig()
            if (currentRoute == SettingsRoute.ADMIN_PLAYERS && onSaveMixById != null) {
              onSaveMixById(
                selectedAdminPlayer.id,
                adminPlayerName,
                adminPlayerAvatar,
                adminChallengeOff,
                adminSelectedModes,
                adminSelectedTopics,
                adminSelectedCustomLevelIds,
              )
            } else if (onSaveMix != null) {
              onSaveMix(
                name,
                selectedAvatar,
                profile.isChallengeOff,
                profile.effectiveModes,
                profile.effectiveTopics,
                profile.effectiveCustomLevelIds,
              )
            } else {
              onSave(name, selectedAvatar, profile.challengeMode, profile.customLevelId)
            }
          },
          modifier = Modifier.height(44.dp).testTag("settings_save_button"),
          shape = RoundedCornerShape(14.dp),
          contentPadding = PaddingValues(horizontal = 14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
        ) {
          Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.save_short),
            maxLines = 1,
            softWrap = false,
          )
        }
      }
    }

    BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
      val isWide = maxWidth >= 680.dp
      val horizontalPad = if (isWide) 24.dp else 16.dp
      val verticalPad = if (isWide) 18.dp else 14.dp

      Box(
        modifier =
          Modifier.fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = horizontalPad, vertical = verticalPad),
        contentAlignment = Alignment.TopCenter,
      ) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .widthIn(max = 720.dp)
              .testTag(if (isWide) "settings_tablet_container" else "settings_phone_container"),
        ) {
          when (currentRoute) {
            SettingsRoute.ROOT -> {
              SettingsRootMenu(
                avatar = selectedAvatar,
                kidName = name.ifBlank { profile.name },
                activeLevelLabel = activeLevelName,
                soundEnabled = profile.soundEnabled,
                syncState = syncState,
                customLevelsCount = customLevels.size,
                customQuestionsCount = customQuestions.size,
                customPagesCount = publishableTemplates.size + syncedTemplates.size,
                onOpenProfile = { currentRoute = SettingsRoute.PROFILE },
                onOpenAdmin = { currentRoute = SettingsRoute.ADMIN_MENU },
              )
            }
            SettingsRoute.PROFILE -> {
              val activeDraft =
                remember(profile, name, selectedAvatar) {
                  profile.copy(
                    name = name.trim().ifBlank { profile.name },
                    avatar = selectedAvatar,
                  )
                }
              ProfileSettingsPage(
                profileId = profile.id,
                profileStatsLabel = profileStatsLabel,
                name = name,
                onNameChange = { name = it },
                selectedAvatar = selectedAvatar,
                onSelectAvatar = { selectedAvatar = it },
                activeMixSummary = activeLevelName,
                soundEnabled = profile.soundEnabled,
                onToggleSound = onToggleSound,
                onShareProfileClick =
                  when {
                    onShareProfileMixJson != null -> {
                      {
                        onShareProfileMixJson(
                          name,
                          selectedAvatar,
                          profile.isChallengeOff,
                          profile.effectiveModes,
                          profile.effectiveTopics,
                          profile.effectiveCustomLevelIds,
                        )
                      }
                    }
                    onShareProfileJson != null -> {
                      {
                        onShareProfileJson(
                          name,
                          selectedAvatar,
                          profile.challengeMode,
                          profile.customLevelId,
                        )
                      }
                    }
                    else -> null
                  },
                onSaveProfileFileClick =
                  if (onSaveProfileMixJsonToUri != null || onSaveProfileJsonToUri != null) {
                    {
                      val suggested = ProfileExportEngine.suggestedFileName(activeDraft)
                      saveProfileFileLauncher.launch(suggested)
                    }
                  } else null,
                onImportProfileClick =
                  if (onImportProfileFromUri != null) {
                    { importProfileFileLauncher.launch(arrayOf("application/json", "*/*")) }
                  } else null,
              )
            }
            SettingsRoute.ADMIN_MENU -> {
              if (!syncState.isAdminUnlocked) {
                ParentPinGatePanel(
                  hasExistingPin = syncState.hasAdminPin,
                  onSetupPin = onSetupAdminPin,
                  onVerifyPin = onVerifyAdminPin,
                  onResetPinAndToken = onResetAdminPin,
                )
              } else {
                AdminHubMenu(
                  syncState = syncState,
                  activeProfile = profile,
                  profilesCount = allProfiles.size,
                  customLevelsCount = customLevels.size,
                  customQuestionsCount = customQuestions.size,
                  syncedPagesCount = syncedTemplates.size,
                  syncUrl = syncUrl,
                  onSyncUrlChange = { syncUrl = it },
                  wifiOnlyAutoSync = wifiOnlyAutoSync,
                  onWifiOnlyChange = { checked ->
                    wifiOnlyAutoSync = checked
                    onSaveSyncSettings(syncUrl, checked)
                  },
                  patInput = patInput,
                  onPatInputChange = { patInput = it },
                  onSaveServerConfig = { persistPendingConfig() },
                  onClearToken = {
                    patInput = ""
                    onClearGitHubToken()
                  },
                  onSyncNow = {
                    onSaveSyncSettings(syncUrl, wifiOnlyAutoSync)
                    onSyncNow(syncUrl)
                  },
                  onPushAll = {
                    persistPendingConfig()
                    if (onPushAllLocalToGitHub != null) {
                      onPushAllLocalToGitHub(syncUrl, fixedPublishFolder)
                    }
                  },
                  onChangePin = { showChangePinDialog = true },
                  onLockAdmin = onLockAdmin,
                  onOpenPlayers = {
                    selectedAdminPlayerId = profile.id
                    currentRoute = SettingsRoute.ADMIN_PLAYERS
                  },
                  onOpenLevels = { currentRoute = SettingsRoute.EDUCATION_LEVELS },
                  onOpenQuestions = { currentRoute = SettingsRoute.CUSTOM_QUESTIONS },
                  onOpenPages = { currentRoute = SettingsRoute.CUSTOM_PAGES },
                )
              }
            }
            SettingsRoute.ADMIN_PLAYERS -> {
              if (!syncState.isAdminUnlocked) {
                ParentPinGatePanel(
                  hasExistingPin = syncState.hasAdminPin,
                  onSetupPin = onSetupAdminPin,
                  onVerifyPin = onVerifyAdminPin,
                  onResetPinAndToken = onResetAdminPin,
                )
              } else {
                AdminPlayersSettingsPage(
                  profiles = allProfiles,
                  activeProfileId = profile.id,
                  selectedPlayer = selectedAdminPlayer,
                  name = adminPlayerName,
                  onNameChange = { adminPlayerName = it },
                  selectedAvatar = adminPlayerAvatar,
                  onSelectAvatar = { adminPlayerAvatar = it },
                  isOff = adminChallengeOff,
                  selectedModes = adminSelectedModes,
                  selectedTopics = adminSelectedTopics,
                  selectedCustomLevelIds = adminSelectedCustomLevelIds,
                  customLevels = customLevels,
                  activeMixSummary = adminLevelName,
                  onSelectPlayer = { chosenId -> selectedAdminPlayerId = chosenId },
                  onAddPlayerClick = {
                    if (onAddPlayerInAdmin != null) {
                      onAddPlayerInAdmin { createdId ->
                        selectedAdminPlayerId = createdId
                      }
                    } else {
                      onAddAnotherKid()
                    }
                  },
                  onConfirmRemovePlayer = { targetId ->
                    if (onRemovePlayerById != null) {
                      onRemovePlayerById(targetId)
                    } else if (canRemoveKid && targetId == profile.id) {
                      onRemoveKid()
                    }
                  },
                  onSelectOff = { adminChallengeOff = true },
                  onToggleMode = { mode ->
                    if (adminChallengeOff) {
                      adminChallengeOff = false
                      adminSelectedModes = setOf(mode)
                    } else if (mode in adminSelectedModes) {
                      val remaining = (adminSelectedModes - mode).size + adminSelectedTopics.size + adminSelectedCustomLevelIds.size
                      if (remaining > 0) adminSelectedModes = adminSelectedModes - mode
                    } else {
                      adminSelectedModes = adminSelectedModes + mode
                    }
                  },
                  onToggleTopic = { topic ->
                    if (adminChallengeOff) {
                      adminChallengeOff = false
                      adminSelectedTopics = setOf(topic)
                    } else if (topic in adminSelectedTopics) {
                      val remaining = adminSelectedModes.size + (adminSelectedTopics - topic).size + adminSelectedCustomLevelIds.size
                      if (remaining > 0) adminSelectedTopics = adminSelectedTopics - topic
                    } else {
                      adminSelectedTopics = adminSelectedTopics + topic
                    }
                  },
                  onToggleCustomLevel = { lvlId ->
                    if (adminChallengeOff) {
                      adminChallengeOff = false
                      adminSelectedCustomLevelIds = setOf(lvlId)
                    } else if (lvlId in adminSelectedCustomLevelIds) {
                      val remaining = adminSelectedModes.size + adminSelectedTopics.size + (adminSelectedCustomLevelIds - lvlId).size
                      if (remaining > 0) adminSelectedCustomLevelIds = adminSelectedCustomLevelIds - lvlId
                    } else {
                      adminSelectedCustomLevelIds = adminSelectedCustomLevelIds + lvlId
                    }
                  },
                  onToggleSound = {
                    if (onToggleSoundById != null) {
                      onToggleSoundById(selectedAdminPlayer.id)
                    } else {
                      onToggleSound()
                    }
                  },
                  onLoadProfileSummary = onLoadProfileSummary,
                  onShareProfileClick =
                    when {
                      onShareProfileMixJsonById != null -> {
                        {
                          onShareProfileMixJsonById(
                            selectedAdminPlayer.id,
                            adminPlayerName,
                            adminPlayerAvatar,
                            adminChallengeOff,
                            adminSelectedModes,
                            adminSelectedTopics,
                            adminSelectedCustomLevelIds,
                          )
                        }
                      }
                      onShareProfileMixJson != null -> {
                        {
                          onShareProfileMixJson(
                            adminPlayerName,
                            adminPlayerAvatar,
                            adminChallengeOff,
                            adminSelectedModes,
                            adminSelectedTopics,
                            adminSelectedCustomLevelIds,
                          )
                        }
                      }
                      else -> null
                    },
                  onSaveProfileFileClick =
                    if (onSaveProfileMixJsonToUriById != null || onSaveProfileMixJsonToUri != null) {
                      {
                        val suggested = ProfileExportEngine.suggestedFileName(adminDraftProfile)
                        saveProfileFileLauncher.launch(suggested)
                      }
                    } else null,
                  onImportProfileClick =
                    if (onImportProfileFromUri != null) {
                      { importProfileFileLauncher.launch(arrayOf("application/json", "*/*")) }
                    } else null,
                )
              }
            }
            SettingsRoute.EDUCATION_LEVELS -> {
              if (!syncState.isAdminUnlocked) {
                ParentPinGatePanel(
                  hasExistingPin = syncState.hasAdminPin,
                  onSetupPin = onSetupAdminPin,
                  onVerifyPin = onVerifyAdminPin,
                  onResetPinAndToken = onResetAdminPin,
                )
              } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                  PublishStatusBanner(syncState = syncState)
                  SettingsSectionCard {
                    CustomLevelsAdminSection(
                      levels = customLevels,
                      customQuestions = customQuestions,
                      syncState = syncState,
                      onCreateNew = {
                        editingLevel = null
                        showLevelEditor = true
                      },
                      onEditLevel = { lvl ->
                        editingLevel = lvl
                        showLevelEditor = true
                      },
                      onDeleteOrRevertLevel = onDeleteCustomLevel,
                      onPublishLevel = { lvl ->
                        persistPendingConfig()
                        onPublishLevel(lvl, syncUrl, fixedPublishFolder)
                      },
                      onPublishAllLevels = { list ->
                        persistPendingConfig()
                        onPublishAllLevels(list, syncUrl, fixedPublishFolder)
                      },
                    )
                  }
                }
              }
            }
            SettingsRoute.CUSTOM_QUESTIONS -> {
              if (!syncState.isAdminUnlocked) {
                ParentPinGatePanel(
                  hasExistingPin = syncState.hasAdminPin,
                  onSetupPin = onSetupAdminPin,
                  onVerifyPin = onVerifyAdminPin,
                  onResetPinAndToken = onResetAdminPin,
                )
              } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                  PublishStatusBanner(syncState = syncState)
                  SettingsSectionCard {
                    CustomQuestionsAdminSection(
                      questions = customQuestions,
                      syncState = syncState,
                      onCreateNew = {
                        editingQuestion = null
                        showQuestionEditor = true
                      },
                      onEditQuestion = { q ->
                        editingQuestion = q
                        showQuestionEditor = true
                      },
                      onDeleteOrRevertQuestion = onDeleteCustomQuestion,
                      onPublishQuestion = { q ->
                        persistPendingConfig()
                        onPublishQuestion(q, syncUrl, fixedPublishFolder)
                      },
                      onPublishAllQuestions = { qList ->
                        persistPendingConfig()
                        onPublishAllQuestions(qList, syncUrl, fixedPublishFolder)
                      },
                      customLevels = customLevels,
                    )
                  }
                }
              }
            }
            SettingsRoute.CUSTOM_PAGES -> {
              if (!syncState.isAdminUnlocked) {
                ParentPinGatePanel(
                  hasExistingPin = syncState.hasAdminPin,
                  onSetupPin = onSetupAdminPin,
                  onVerifyPin = onVerifyAdminPin,
                  onResetPinAndToken = onResetAdminPin,
                )
              } else {
                PagesSettingsPage(
                  syncState = syncState,
                  publishableTemplates = publishableTemplates,
                  syncedTemplates = syncedTemplates,
                  onPublishTemplate = { tpl ->
                    persistPendingConfig()
                    onPublishTemplate(tpl, syncUrl, fixedPublishFolder)
                  },
                  onPublishAll = { list ->
                    persistPendingConfig()
                    onPublishAll(list, syncUrl, fixedPublishFolder)
                  },
                )
              }
            }
          }
        }
      }
    }
  }

  if (showLevelEditor) {
    CustomLevelEditorDialog(
      initialLevel = editingLevel,
      onSave = onSaveCustomLevel,
      onDismiss = {
        showLevelEditor = false
        editingLevel = null
      },
    )
  }

  if (showQuestionEditor) {
    val savedCustomTypes =
      remember(customQuestions) {
        customQuestions
          .map { it.effectiveQuestionType() }
          .filter { it.isNotBlank() }
          .distinctBy { it.lowercase() }
      }
    val defaultTargetMode =
      profile.effectiveModes.firstOrNull() ?: profile.challengeMode.takeIf { it != ChallengeMode.OFF } ?: ChallengeMode.PRE_K
    CustomQuestionEditorDialog(
      initialQuestion = editingQuestion,
      defaultMode = defaultTargetMode,
      onSave = onSaveCustomQuestion,
      onDismiss = {
        showQuestionEditor = false
        editingQuestion = null
      },
      customLevels = customLevels,
      defaultCustomLevelId = profile.effectiveCustomLevelIds.firstOrNull() ?: profile.customLevelId,
      existingQuestionTypes = savedCustomTypes,
    )
  }

  if (showChangePinDialog) {
    ParentPinPromptDialog(
      hasExistingPin = false,
      titleOverride = "Change Parent PIN",
      onSetupPin = { newPin ->
        val ok = onSetupAdminPin(newPin)
        if (ok) showChangePinDialog = false
        ok
      },
      onVerifyPin = { false },
      onDismiss = { showChangePinDialog = false },
    )
  }
  }
}

@Composable
private fun SettingsRootMenu(
  avatar: String,
  kidName: String,
  activeLevelLabel: String,
  soundEnabled: Boolean,
  syncState: SyncSettingsUiState,
  customLevelsCount: Int,
  customQuestionsCount: Int,
  customPagesCount: Int,
  onOpenProfile: () -> Unit,
  onOpenAdmin: () -> Unit,
) {
  val soundLabel = if (soundEnabled) "Sound on" else "Muted"
  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    SettingsSectionCard {
      Text(
        text = "Settings",
        style = MaterialTheme.typography.titleLarge,
        color = IndigoDeep,
      )
      SettingsMenuRow(
        title = stringResource(R.string.settings_nav_profile),
        subtitle = "$avatar $kidName • $activeLevelLabel • $soundLabel",
        icon = Icons.Filled.Person,
        onClick = onOpenProfile,
        testTag = "settings_row_profile",
      )
      SettingsMenuRow(
        title = stringResource(R.string.settings_nav_admin),
        subtitle = "Players, content sync & push, and server token",
        icon = Icons.Filled.AdminPanelSettings,
        onClick = onOpenAdmin,
        testTag = "settings_row_admin",
        badgeText = if (syncState.isAdminUnlocked) "Unlocked" else "PIN",
        trailingIcon = if (syncState.isAdminUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
        trailingTint = if (syncState.isAdminUnlocked) EmeraldSuccess else IndigoPrimary,
      )
    }

    SettingsSectionCard {
      Text(
        text = "Library Summary",
        style = MaterialTheme.typography.titleMedium,
        color = IndigoDeep,
      )
      Text(
        text = "$customLevelsCount custom level(s) • $customQuestionsCount custom question(s) • $customPagesCount custom/synced page(s)",
        style = MaterialTheme.typography.bodyMedium,
        color = SlateMuted,
      )
    }
  }
}

@Composable
private fun AdminHubMenu(
  syncState: SyncSettingsUiState,
  activeProfile: KidProfile,
  profilesCount: Int,
  customLevelsCount: Int,
  customQuestionsCount: Int,
  syncedPagesCount: Int,
  syncUrl: String,
  onSyncUrlChange: (String) -> Unit,
  wifiOnlyAutoSync: Boolean,
  onWifiOnlyChange: (Boolean) -> Unit,
  patInput: String,
  onPatInputChange: (String) -> Unit,
  onSaveServerConfig: () -> Unit,
  onClearToken: () -> Unit,
  onSyncNow: () -> Unit,
  onPushAll: () -> Unit,
  onChangePin: () -> Unit,
  onLockAdmin: () -> Unit,
  onOpenPlayers: () -> Unit,
  onOpenLevels: () -> Unit,
  onOpenQuestions: () -> Unit,
  onOpenPages: () -> Unit,
) {
  val totalPending = syncState.totalPendingPushCount
  val pendingSummaryText =
    if (totalPending > 0) {
      "To push: ${syncState.pendingLevelsCount} level(s) • ${syncState.pendingQuestionsCount} question(s) • ${syncState.pendingPagesCount} page(s)"
    } else {
      "All local levels, questions & pages are synced"
    }

  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    AdminUnlockedBar(onChangePin = onChangePin, onLockAdmin = onLockAdmin, showChangePin = true)

    // 1. Parallel Players Card
    SettingsSectionCard(modifier = Modifier.testTag("admin_card_players")) {
      Text(
        text = "Players",
        style = MaterialTheme.typography.titleLarge,
        color = IndigoDeep,
      )
      SettingsMenuRow(
        title = stringResource(R.string.settings_nav_players),
        subtitle = "$profilesCount player(s) • Active: ${activeProfile.avatar} ${activeProfile.name}",
        icon = Icons.Filled.Group,
        onClick = onOpenPlayers,
        testTag = "settings_row_players",
        badgeText = "$profilesCount",
      )
    }

    // 2. Parallel Content Card (Sync + Push All + Levels / Questions / Pages together)
    SettingsSectionCard(modifier = Modifier.testTag("admin_card_content")) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Content",
          style = MaterialTheme.typography.titleLarge,
          color = IndigoDeep,
        )
        if (totalPending > 0) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = IndigoContainer,
          ) {
            Text(
              text = "$totalPending to push",
              style = MaterialTheme.typography.labelMedium,
              color = IndigoDeep,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
      }

      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, BorderSoft),
        modifier = Modifier.fillMaxWidth().testTag("admin_pending_summary"),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = pendingSummaryText,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (totalPending > 0) IndigoDeep else SlateInk,
          )
          Text(
            text = "Cached offline: ${syncState.syncedLevelsCount} level(s) • ${syncState.syncedQuestionsCount} question(s) • ${syncState.syncedCount} page(s)",
            style = MaterialTheme.typography.bodySmall,
            color = SlateMuted,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = onSyncNow,
          enabled = !syncState.isSyncing && !syncState.isPublishing,
          modifier = Modifier.weight(1f).height(48.dp).testTag("settings_sync_now_button"),
          shape = RoundedCornerShape(14.dp),
          contentPadding = PaddingValues(horizontal = 10.dp),
        ) {
          if (syncState.isSyncing) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
          } else {
            Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
          }
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.sync_now), maxLines = 1, softWrap = false)
        }

        Button(
          onClick = onPushAll,
          enabled = totalPending > 0 && !syncState.isPublishing && !syncState.isSyncing,
          modifier = Modifier.weight(1f).height(48.dp).testTag("admin_push_all_button"),
          shape = RoundedCornerShape(14.dp),
          contentPadding = PaddingValues(horizontal = 10.dp),
        ) {
          if (syncState.isPublishingAll) {
            CircularProgressIndicator(
              modifier = Modifier.size(16.dp),
              strokeWidth = 2.dp,
              color = Color.White,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = syncState.publishProgressText.ifBlank { "Pushing…" },
              maxLines = 1,
              softWrap = false,
            )
          } else {
            Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text =
                if (totalPending > 0) "${stringResource(R.string.push_all)} ($totalPending)"
                else stringResource(R.string.push_all),
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      SettingsMenuRow(
        title = stringResource(R.string.settings_nav_levels),
        subtitle = "Create practice targets & assign built-in topics or questions",
        icon = Icons.Filled.School,
        onClick = onOpenLevels,
        testTag = "settings_row_levels",
        badgeText =
          when {
            syncState.pendingLevelsCount > 0 -> "${syncState.pendingLevelsCount} to push"
            customLevelsCount > 0 -> "$customLevelsCount"
            else -> null
          },
      )
      SettingsMenuRow(
        title = stringResource(R.string.settings_nav_questions),
        subtitle = "Write math, spelling, or language questions & publish",
        icon = Icons.Filled.Quiz,
        onClick = onOpenQuestions,
        testTag = "settings_row_questions",
        badgeText =
          when {
            syncState.pendingQuestionsCount > 0 -> "${syncState.pendingQuestionsCount} to push"
            customQuestionsCount > 0 -> "$customQuestionsCount"
            else -> null
          },
      )
      SettingsMenuRow(
        title = stringResource(R.string.settings_nav_pages),
        subtitle = "Inspect & publish custom or synced coloring pages",
        icon = Icons.Filled.Palette,
        onClick = onOpenPages,
        testTag = "settings_row_pages",
        badgeText =
          when {
            syncState.pendingPagesCount > 0 -> "${syncState.pendingPagesCount} to push"
            syncedPagesCount > 0 -> "$syncedPagesCount"
            else -> null
          },
      )
    }

    // 3. Parallel Server Card (Wi-Fi sync + Developer Token + Optional collapsed Custom URL)
    AdminServerCard(
      syncState = syncState,
      syncUrl = syncUrl,
      onSyncUrlChange = onSyncUrlChange,
      wifiOnlyAutoSync = wifiOnlyAutoSync,
      onWifiOnlyChange = onWifiOnlyChange,
      patInput = patInput,
      onPatInputChange = onPatInputChange,
      onSaveConfig = onSaveServerConfig,
      onClearToken = onClearToken,
    )

    // 4. Full Status Readout (top-level only)
    SyncStatusCard(syncState = syncState)
  }
}
