package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ProfileSummaryCounts
import com.example.engine.ProfileExportEngine
import com.example.model.ChallengeMode
import com.example.model.CustomEducationLevel
import com.example.model.KID_AVATARS
import com.example.model.KidProfile
import com.example.model.PracticeTopic
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.IndigoDeep
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SlateMuted

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AdminPlayersSettingsPage(
  profiles: List<KidProfile>,
  activeProfileId: String,
  selectedPlayer: KidProfile,
  name: String,
  onNameChange: (String) -> Unit,
  selectedAvatar: String,
  onSelectAvatar: (String) -> Unit,
  isOff: Boolean,
  selectedModes: Set<ChallengeMode>,
  selectedTopics: Set<PracticeTopic>,
  selectedCustomLevelIds: Set<String>,
  customLevels: List<CustomEducationLevel>,
  activeMixSummary: String,
  onSelectPlayer: (String) -> Unit,
  onAddPlayerClick: () -> Unit,
  onConfirmRemovePlayer: (String) -> Unit,
  onSelectOff: () -> Unit,
  onToggleMode: (ChallengeMode) -> Unit,
  onToggleTopic: (PracticeTopic) -> Unit,
  onToggleCustomLevel: (String) -> Unit,
  onToggleSound: () -> Unit,
  onLoadProfileSummary: (suspend (String) -> ProfileSummaryCounts)? = null,
  onShareProfileClick: (() -> Unit)? = null,
  onSaveProfileFileClick: (() -> Unit)? = null,
  onImportProfileClick: (() -> Unit)? = null,
) {
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current
  var dropdownExpanded by remember { mutableStateOf(false) }
  var showLoudDeleteDialog by remember { mutableStateOf(false) }
  var summaryCounts by remember(selectedPlayer.id) { mutableStateOf<ProfileSummaryCounts?>(null) }

  LaunchedEffect(selectedPlayer.id, profiles.size) {
    summaryCounts = onLoadProfileSummary?.invoke(selectedPlayer.id)
  }

  val canRemove = profiles.size > 1
  val selectedCode = remember(selectedPlayer.id) { ProfileExportEngine.shortProfileCode(selectedPlayer.id) }
  val selectedDisplayLabel =
    buildString {
      append(selectedPlayer.avatar)
      append(" ")
      append(name.trim().ifBlank { selectedPlayer.name })
      append(" • #")
      append(selectedCode)
      if (selectedPlayer.id == activeProfileId) {
        append(" (Active)")
      }
    }

  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    SettingsSectionCard(modifier = Modifier.testTag("admin_players_management_card")) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Manage Players",
          style = MaterialTheme.typography.titleLarge,
          color = IndigoDeep,
        )
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = IndigoContainer,
        ) {
          Text(
            text = "${profiles.size} player(s)",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = IndigoDeep,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      ExposedDropdownMenuBox(
        expanded = dropdownExpanded,
        onExpandedChange = { dropdownExpanded = it },
      ) {
        OutlinedTextField(
          value = selectedDisplayLabel,
          onValueChange = {},
          readOnly = true,
          label = { Text("Select Player to Edit") },
          trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier =
            Modifier.fillMaxWidth()
              .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
              .testTag("admin_player_dropdown"),
        )
        ExposedDropdownMenu(
          expanded = dropdownExpanded,
          onDismissRequest = { dropdownExpanded = false },
        ) {
          profiles.forEach { candidate ->
            val candidateCode = ProfileExportEngine.shortProfileCode(candidate.id)
            val isCurrentActive = candidate.id == activeProfileId
            val candidateSummary = candidate.levelSummaryLabel(customLevels)
            DropdownMenuItem(
              text = {
                Column {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Text(
                      text = "${candidate.avatar} ${candidate.name}",
                      style = MaterialTheme.typography.bodyLarge,
                      fontWeight = FontWeight.SemiBold,
                      color = IndigoDeep,
                    )
                    if (isCurrentActive) {
                      Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = EmeraldSuccess.copy(alpha = 0.16f),
                      ) {
                        Text(
                          text = "Active",
                          style = MaterialTheme.typography.labelSmall,
                          color = EmeraldSuccess,
                          fontWeight = FontWeight.Bold,
                          modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                      }
                    }
                  }
                  Text(
                    text = "#$candidateCode • $candidateSummary",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              },
              onClick = {
                dropdownExpanded = false
                onSelectPlayer(candidate.id)
              },
              modifier = Modifier.testTag("admin_player_option_${candidate.id}"),
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = onAddPlayerClick,
          modifier = Modifier.weight(1f).height(48.dp).testTag("admin_add_player_button"),
          shape = RoundedCornerShape(14.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = IndigoPrimary,
              contentColor = Color.White,
            ),
          contentPadding = PaddingValues(horizontal = 12.dp),
        ) {
          Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Add Player", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
        }

        Button(
          onClick = { showLoudDeleteDialog = true },
          enabled = canRemove,
          modifier = Modifier.weight(1f).height(48.dp).testTag("admin_remove_player_button"),
          shape = RoundedCornerShape(14.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = Color(0xFFFEE2E2),
              contentColor = Color(0xFF991B1B),
              disabledContainerColor = Color(0xFFF1F5F9),
              disabledContentColor = SlateMuted,
            ),
          contentPadding = PaddingValues(horizontal = 12.dp),
        ) {
          Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Remove", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
        }
      }
    }

    SettingsSectionCard {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Player Details",
          style = MaterialTheme.typography.titleLarge,
          color = IndigoDeep,
        )
        if (selectedPlayer.id == activeProfileId) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = EmeraldSuccess.copy(alpha = 0.15f),
          ) {
            Text(
              text = "Currently Playing",
              style = MaterialTheme.typography.labelMedium,
              color = EmeraldSuccess,
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
      }

      OutlinedTextField(
        value = name,
        onValueChange = { if (it.length <= 16) onNameChange(it) },
        label = { Text(stringResource(R.string.name_label)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions =
          KeyboardActions(
            onDone = {
              keyboardController?.hide()
              focusManager.clearFocus(force = true)
            },
          ),
        modifier = Modifier.fillMaxWidth().testTag("admin_player_name_input"),
        shape = RoundedCornerShape(14.dp),
      )

      Text(
        text = stringResource(R.string.avatar_label),
        style = MaterialTheme.typography.titleMedium,
        color = SlateInk,
      )

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        KID_AVATARS.forEach { emoji ->
          val isSelected = emoji == selectedAvatar
          Surface(
            onClick = { onSelectAvatar(emoji) },
            modifier = Modifier.size(52.dp),
            shape = RoundedCornerShape(14.dp),
            color = if (isSelected) IndigoContainer else Color(0xFFF1F5F9),
            border =
              BorderStroke(
                width = 2.dp,
                color = if (isSelected) IndigoPrimary else Color.Transparent,
              ),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(text = emoji, fontSize = 26.sp)
            }
          }
        }
      }

      HorizontalDivider(color = BorderSoft)

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.sound_effects_label),
            style = MaterialTheme.typography.titleMedium,
            color = IndigoDeep,
          )
          Text(
            text = stringResource(R.string.sound_effects_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = SlateMuted,
          )
        }
        Switch(
          checked = selectedPlayer.soundEnabled,
          onCheckedChange = { onToggleSound() },
          modifier = Modifier.testTag("admin_player_sound_switch"),
        )
      }
    }

    ChallengeMixEditorCard(
      isOff = isOff,
      selectedModes = selectedModes,
      selectedTopics = selectedTopics,
      selectedCustomLevelIds = selectedCustomLevelIds,
      customLevels = customLevels,
      activeMixSummary = activeMixSummary,
      onSelectOff = onSelectOff,
      onToggleMode = onToggleMode,
      onToggleTopic = onToggleTopic,
      onToggleCustomLevel = onToggleCustomLevel,
    )

    if (onShareProfileClick != null || onSaveProfileFileClick != null || onImportProfileClick != null) {
      val statsLabel =
        summaryCounts?.let { "${it.completedCount} completed • ${it.stickerCount} sticker(s)" } ?: ""
      ProfileBackupCard(
        profileId = selectedPlayer.id,
        profileStatsLabel = statsLabel,
        onShareProfileClick = onShareProfileClick,
        onSaveProfileFileClick = onSaveProfileFileClick,
        onImportProfileClick = onImportProfileClick,
      )
    }
  }

  if (showLoudDeleteDialog) {
    AdminRemovePlayerWarningDialog(
      player = selectedPlayer,
      summary = summaryCounts,
      onConfirmDelete = {
        showLoudDeleteDialog = false
        onConfirmRemovePlayer(selectedPlayer.id)
      },
      onDismiss = { showLoudDeleteDialog = false },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChallengeMixEditorCard(
  isOff: Boolean,
  selectedModes: Set<ChallengeMode>,
  selectedTopics: Set<PracticeTopic>,
  selectedCustomLevelIds: Set<String>,
  customLevels: List<CustomEducationLevel>,
  activeMixSummary: String,
  onSelectOff: () -> Unit,
  onToggleMode: (ChallengeMode) -> Unit,
  onToggleTopic: (PracticeTopic) -> Unit,
  onToggleCustomLevel: (String) -> Unit,
) {
  SettingsSectionCard {
    Text(
      text = stringResource(R.string.challenge_level_label),
      style = MaterialTheme.typography.titleLarge,
      color = IndigoDeep,
    )
    Text(
      text = "Active mix: $activeMixSummary",
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = FontWeight.SemiBold,
      color = IndigoPrimary,
      modifier = Modifier.testTag("profile_mix_summary_label"),
    )

    Text(
      text = "Preset Levels (tap any combination, or Off)",
      style = MaterialTheme.typography.labelLarge,
      color = SlateInk,
    )
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      listOf(ChallengeMode.PRE_K, ChallengeMode.KINDER, ChallengeMode.OLDER).forEach { mode ->
        val checked = !isOff && mode in selectedModes
        FilterChip(
          selected = checked,
          onClick = { onToggleMode(mode) },
          leadingIcon =
            if (checked) {
              { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
            } else null,
          label = { Text(mode.label, maxLines = 1) },
          modifier = Modifier.testTag("challenge_mode_${mode.key}"),
        )
      }
      FilterChip(
        selected = isOff,
        onClick = onSelectOff,
        leadingIcon =
          if (isOff) {
            { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
          } else null,
        label = { Text(ChallengeMode.OFF.label, maxLines = 1) },
        modifier = Modifier.testTag("challenge_mode_off"),
      )
    }

    HorizontalDivider(color = BorderSoft)

    Text(
      text = "Fine Control: Mix Individual Topics",
      style = MaterialTheme.typography.labelLarge,
      color = SlateInk,
    )
    Text(
      text = "Pick exact skills like Spanish + Older Math, or Early Spelling + Patterns.",
      style = MaterialTheme.typography.bodySmall,
      color = SlateMuted,
    )
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      PracticeTopic.entries.forEach { topic ->
        val checked = !isOff && topic in selectedTopics
        FilterChip(
          selected = checked,
          onClick = { onToggleTopic(topic) },
          leadingIcon =
            if (checked) {
              { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
            } else null,
          label = { Text(topic.label, maxLines = 1) },
          modifier = Modifier.testTag("challenge_topic_${topic.key}"),
        )
      }
    }

    if (customLevels.isNotEmpty()) {
      HorizontalDivider(color = BorderSoft)
      Text(
        text = "Custom Education Levels",
        style = MaterialTheme.typography.labelLarge,
        color = SlateInk,
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        customLevels.forEach { lvl ->
          val checked = !isOff && lvl.id in selectedCustomLevelIds
          FilterChip(
            selected = checked,
            onClick = { onToggleCustomLevel(lvl.id) },
            leadingIcon =
              if (checked) {
                { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
              } else null,
            label = { Text(lvl.name, maxLines = 1) },
            modifier = Modifier.testTag("challenge_custom_level_${lvl.id}"),
          )
        }
      }
    }

    Surface(
      shape = RoundedCornerShape(14.dp),
      color = Color(0xFFF8FAFC),
      border = BorderStroke(1.dp, BorderSoft),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text(
        text = stringResource(R.string.settings_offline_note),
        style = MaterialTheme.typography.bodyMedium,
        color = SlateMuted,
        modifier = Modifier.padding(12.dp),
      )
    }
  }
}

@Composable
fun ProfileBackupCard(
  profileId: String,
  profileStatsLabel: String,
  onShareProfileClick: (() -> Unit)?,
  onSaveProfileFileClick: (() -> Unit)?,
  onImportProfileClick: (() -> Unit)?,
) {
  SettingsSectionCard {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stringResource(R.string.profile_backup_title),
        style = MaterialTheme.typography.titleMedium,
        color = IndigoDeep,
        modifier = Modifier.weight(1f),
      )
      if (profileId.isNotBlank()) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = IndigoContainer,
          modifier = Modifier.testTag("settings_profile_id_badge"),
        ) {
          Text(
            text = "ID #${ProfileExportEngine.shortProfileCode(profileId)}",
            style = MaterialTheme.typography.labelMedium,
            color = IndigoDeep,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }
    }

    Text(
      text =
        if (profileStatsLabel.isNotBlank()) {
          "$profileStatsLabel • ${stringResource(R.string.profile_backup_subtitle)}"
        } else {
          stringResource(R.string.profile_backup_subtitle)
        },
      style = MaterialTheme.typography.bodySmall,
      color = SlateMuted,
    )

    if (onShareProfileClick != null || onSaveProfileFileClick != null) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (onShareProfileClick != null) {
          Button(
            onClick = onShareProfileClick,
            modifier =
              Modifier.weight(1f).height(48.dp).testTag("settings_export_share_profile_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
          ) {
            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.share_profile_json), maxLines = 1, softWrap = false)
          }
        }
        if (onSaveProfileFileClick != null) {
          OutlinedButton(
            onClick = onSaveProfileFileClick,
            modifier =
              Modifier.weight(1f).height(48.dp).testTag("settings_export_save_profile_button"),
            shape = RoundedCornerShape(14.dp),
          ) {
            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.save_profile_json), maxLines = 1, softWrap = false)
          }
        }
      }
    }

    if (onImportProfileClick != null) {
      OutlinedButton(
        onClick = onImportProfileClick,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_import_profile_button"),
        shape = RoundedCornerShape(14.dp),
      ) {
        Icon(Icons.Filled.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("${stringResource(R.string.import_profile_json)} (.json)", maxLines = 1, softWrap = false)
      }
    }
  }
}

@Composable
private fun AdminRemovePlayerWarningDialog(
  player: KidProfile,
  summary: ProfileSummaryCounts?,
  onConfirmDelete: () -> Unit,
  onDismiss: () -> Unit,
) {
  val shortCode = ProfileExportEngine.shortProfileCode(player.id)
  val progressDetail =
    if (summary != null) {
      "${summary.completedCount} completed picture(s), ${summary.inProgressCount} in-progress coloring(s), ${summary.stickerPageCount} sticker page(s), and ${summary.stickerCount} sticker(s)"
    } else {
      "all saved coloring pages, in-progress pictures, and sticker book pages"
    }

  AlertDialog(
    onDismissRequest = onDismiss,
    modifier = Modifier.testTag("admin_remove_player_dialog"),
    title = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFFEE2E2),
          border = BorderStroke(1.5.dp, CoralError),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Warning,
              contentDescription = null,
              tint = Color(0xFF991B1B),
              modifier = Modifier.size(22.dp),
            )
            Text(
              text = "PERMANENTLY DELETE PROGRESS",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.ExtraBold,
              color = Color(0xFF991B1B),
            )
          }
        }
        Text(
          text = "Remove ${player.avatar} ${player.name} (#$shortCode)?",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = IndigoDeep,
        )
      }
    },
    text = {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFFEF2F2),
        border = BorderStroke(1.dp, CoralError.copy(alpha = 0.5f)),
      ) {
        Text(
          text =
            "WARNING: This will permanently erase ${player.name}'s profile and ALL progress, including $progressDetail. This cannot be undone!",
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.Medium,
          color = Color(0xFF7F1D1D),
          modifier = Modifier.padding(12.dp),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = onConfirmDelete,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = CoralError,
            contentColor = Color.White,
          ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.height(48.dp).testTag("admin_confirm_remove_player_button"),
      ) {
        Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Delete All Progress", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.height(48.dp).testTag("admin_cancel_remove_player_button"),
      ) {
        Text("Cancel")
      }
    },
  )
}
