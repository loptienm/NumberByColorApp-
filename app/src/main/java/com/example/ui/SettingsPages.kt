package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.PageExportEngine
import com.example.engine.RemoteCatalogSyncEngine
import com.example.model.KID_AVATARS
import com.example.model.PictureTemplate
import com.example.ui.components.PixelPreviewCanvas
import com.example.ui.components.PreviewRenderMode
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.IndigoDeep
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SlateMuted

@Composable
fun SettingsSectionCard(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    color = Color.White,
    border = BorderStroke(1.5.dp, BorderSoft),
    shadowElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      content()
    }
  }
}

@Composable
fun SettingsMenuRow(
  title: String,
  subtitle: String,
  icon: ImageVector,
  onClick: () -> Unit,
  testTag: String,
  badgeText: String? = null,
  trailingIcon: ImageVector? = null,
  trailingTint: Color = IndigoPrimary,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    color = Color(0xFFF8FAFC),
    border = BorderStroke(1.dp, BorderSoft),
    modifier = Modifier.fillMaxWidth().testTag(testTag),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = IndigoContainer,
        modifier = Modifier.size(42.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = IndigoPrimary,
            modifier = Modifier.size(22.dp),
          )
        }
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          color = IndigoDeep,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = SlateMuted,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      if (!badgeText.isNullOrBlank()) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = IndigoContainer.copy(alpha = 0.75f),
        ) {
          Text(
            text = badgeText,
            style = MaterialTheme.typography.labelMedium,
            color = IndigoDeep,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      if (trailingIcon != null) {
        Icon(
          imageVector = trailingIcon,
          contentDescription = null,
          tint = trailingTint,
          modifier = Modifier.size(18.dp),
        )
      }

      Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = SlateMuted,
        modifier = Modifier.size(24.dp),
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSettingsPage(
  profileId: String = "",
  profileStatsLabel: String = "",
  name: String,
  onNameChange: (String) -> Unit,
  selectedAvatar: String,
  onSelectAvatar: (String) -> Unit,
  activeMixSummary: String,
  soundEnabled: Boolean,
  onToggleSound: () -> Unit,
  onShareProfileClick: (() -> Unit)? = null,
  onSaveProfileFileClick: (() -> Unit)? = null,
  onImportProfileClick: (() -> Unit)? = null,
) {
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current

  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    SettingsSectionCard {
      Text(
        text = "Kid Profile",
        style = MaterialTheme.typography.titleLarge,
        color = IndigoDeep,
      )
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
        modifier = Modifier.fillMaxWidth().testTag("settings_name_input"),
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

      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, BorderSoft),
        modifier = Modifier.fillMaxWidth().testTag("profile_readonly_level_badge"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.School,
            contentDescription = null,
            tint = IndigoPrimary,
            modifier = Modifier.size(20.dp),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Learning Level: $activeMixSummary",
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.SemiBold,
              color = IndigoDeep,
            )
            Text(
              text = "Levels, adding players & removing players are managed in Admin → Player Settings.",
              style = MaterialTheme.typography.bodySmall,
              color = SlateMuted,
            )
          }
        }
      }
    }

    SettingsSectionCard {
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
          checked = soundEnabled,
          onCheckedChange = { onToggleSound() },
          modifier = Modifier.testTag("settings_sound_switch"),
        )
      }
    }

    if (onShareProfileClick != null || onSaveProfileFileClick != null || onImportProfileClick != null) {
      ProfileBackupCard(
        profileId = profileId,
        profileStatsLabel = profileStatsLabel,
        onShareProfileClick = onShareProfileClick,
        onSaveProfileFileClick = onSaveProfileFileClick,
        onImportProfileClick = onImportProfileClick,
      )
    }
  }
}

@Composable
fun AdminUnlockedBar(
  onChangePin: () -> Unit,
  onLockAdmin: () -> Unit,
  showChangePin: Boolean = true,
) {
  SettingsSectionCard {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = EmeraldSuccess.copy(alpha = 0.14f),
        modifier = Modifier.weight(1f),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.LockOpen,
            contentDescription = null,
            tint = EmeraldSuccess,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "Admin Unlocked",
            style = MaterialTheme.typography.labelLarge,
            color = EmeraldSuccess,
            maxLines = 1,
            softWrap = false,
          )
        }
      }

      if (showChangePin) {
        OutlinedButton(
          onClick = onChangePin,
          modifier = Modifier.height(44.dp).testTag("admin_change_pin_button"),
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(horizontal = 10.dp),
        ) {
          Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Change PIN", maxLines = 1, softWrap = false)
        }
      }

      OutlinedButton(
        onClick = onLockAdmin,
        modifier = Modifier.height(44.dp).testTag("admin_lock_button"),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 10.dp),
      ) {
        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Lock", maxLines = 1, softWrap = false)
      }
    }
  }
}

@Composable
fun PublishStatusBanner(
  syncState: SyncSettingsUiState,
  modifier: Modifier = Modifier,
) {
  val showProgress = syncState.isPublishing
  val showError = !syncState.isPublishing && syncState.lastPublishIsError && syncState.lastPublishStatus.isNotBlank()

  AnimatedVisibility(visible = showProgress || showError, modifier = modifier.fillMaxWidth()) {
    if (showProgress) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = IndigoContainer,
        border = BorderStroke(1.dp, IndigoPrimary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth().testTag("admin_inline_publish_banner"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          CircularProgressIndicator(
            modifier = Modifier.size(16.dp),
            strokeWidth = 2.dp,
            color = IndigoPrimary,
          )
          val progressSuffix =
            if (syncState.publishProgressText.isNotBlank()) " (${syncState.publishProgressText})" else ""
          Text(
            text = "Publishing to GitHub$progressSuffix…",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = IndigoDeep,
          )
        }
      }
    } else if (showError) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFFEF2F2),
        border = BorderStroke(1.dp, CoralError.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth().testTag("admin_inline_publish_error_banner"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Warning,
            contentDescription = null,
            tint = CoralError,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = syncState.lastPublishStatus,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF991B1B),
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
fun AdminServerCard(
  syncState: SyncSettingsUiState,
  syncUrl: String,
  onSyncUrlChange: (String) -> Unit,
  wifiOnlyAutoSync: Boolean,
  onWifiOnlyChange: (Boolean) -> Unit,
  patInput: String,
  onPatInputChange: (String) -> Unit,
  onSaveConfig: () -> Unit,
  onClearToken: () -> Unit,
) {
  var showPatPlain by remember { mutableStateOf(false) }
  var showCustomUrl by remember { mutableStateOf(false) }
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current

  SettingsSectionCard(modifier = Modifier.testTag("admin_card_server")) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Filled.CloudSync, contentDescription = null, tint = IndigoPrimary)
        Text(
          text = "Server",
          style = MaterialTheme.typography.titleLarge,
          color = IndigoDeep,
        )
      }

      if (syncState.hasPublishToken) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = EmeraldSuccess.copy(alpha = 0.14f),
        ) {
          Text(
            text = "Token ready",
            style = MaterialTheme.typography.labelMedium,
            color = EmeraldSuccess,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Wi-Fi only auto-updates",
          style = MaterialTheme.typography.titleSmall,
          color = SlateInk,
        )
        Text(
          text = "Always playable offline once synced",
          style = MaterialTheme.typography.bodySmall,
          color = SlateMuted,
        )
      }
      Switch(
        checked = wifiOnlyAutoSync,
        onCheckedChange = { checked ->
          onWifiOnlyChange(checked)
        },
        modifier = Modifier.testTag("settings_wifi_only_switch"),
      )
    }

    HorizontalDivider(color = BorderSoft)

    Text(
      text =
        if (syncState.hasPublishToken) {
          "Developer token saved (${syncState.maskedPublishToken}). Kids' tablets stay read-only without a token."
        } else {
          "Add a GitHub developer token (PAT) to push levels, questions, and coloring pages from this device."
        },
      style = MaterialTheme.typography.bodySmall,
      color = SlateMuted,
    )

    OutlinedTextField(
      value = patInput,
      onValueChange = onPatInputChange,
      label = {
        Text(
          if (syncState.hasPublishToken) "Replace Developer Token (PAT)"
          else stringResource(R.string.github_pat_label)
        )
      },
      placeholder = { Text("github_pat_...") },
      singleLine = true,
      keyboardOptions =
        KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
      keyboardActions =
        KeyboardActions(
          onDone = {
            keyboardController?.hide()
            focusManager.clearFocus(force = true)
            onSaveConfig()
          },
        ),
      visualTransformation =
        if (showPatPlain) VisualTransformation.None else PasswordVisualTransformation(),
      trailingIcon = {
        IconButton(onClick = { showPatPlain = !showPatPlain }) {
          Icon(
            imageVector =
              if (showPatPlain) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
            contentDescription = if (showPatPlain) "Hide token" else "Show token",
          )
        }
      },
      modifier = Modifier.fillMaxWidth().testTag("admin_github_pat_input"),
      shape = RoundedCornerShape(14.dp),
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Button(
        onClick = onSaveConfig,
        modifier = Modifier.weight(1f).height(48.dp).testTag("admin_save_token_button"),
        shape = RoundedCornerShape(14.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = IndigoContainer,
            contentColor = IndigoDeep,
          ),
      ) {
        Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = if (patInput.isNotBlank()) "Save Token" else "Save Server",
          maxLines = 1,
          softWrap = false,
        )
      }

      if (syncState.hasPublishToken) {
        OutlinedButton(
          onClick = onClearToken,
          modifier = Modifier.height(48.dp).testTag("admin_clear_token_button"),
          shape = RoundedCornerShape(14.dp),
          contentPadding = PaddingValues(horizontal = 14.dp),
        ) {
          Icon(
            Icons.Filled.Delete,
            contentDescription = null,
            tint = CoralError,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("Clear", color = CoralError, maxLines = 1, softWrap = false)
        }
      }
    }

    TextButton(
      onClick = { showCustomUrl = !showCustomUrl },
      contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
      modifier = Modifier.testTag("admin_toggle_server_url"),
    ) {
      Icon(
        imageVector = if (showCustomUrl) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
        contentDescription = null,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = if (showCustomUrl) "Hide custom server URL" else "Custom server URL (optional)",
        style = MaterialTheme.typography.labelLarge,
      )
    }

    AnimatedVisibility(visible = showCustomUrl) {
      OutlinedTextField(
        value = syncUrl,
        onValueChange = onSyncUrlChange,
        label = { Text(stringResource(R.string.sync_url_label)) },
        placeholder = { Text(RemoteCatalogSyncEngine.DEFAULT_SYNC_SOURCE_URL) },
        singleLine = true,
        keyboardOptions =
          KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
        keyboardActions =
          KeyboardActions(
            onDone = {
              keyboardController?.hide()
              focusManager.clearFocus(force = true)
              onSaveConfig()
            },
          ),
        modifier = Modifier.fillMaxWidth().testTag("settings_sync_url_input"),
        shape = RoundedCornerShape(14.dp),
      )
    }
  }
}

@Composable
fun PagesSettingsPage(
  syncState: SyncSettingsUiState,
  publishableTemplates: List<PictureTemplate>,
  syncedTemplates: List<PictureTemplate>,
  onPublishTemplate: (PictureTemplate) -> Unit,
  onPublishAll: (List<PictureTemplate>) -> Unit,
) {
  val publishableIds = remember(publishableTemplates) { publishableTemplates.mapTo(mutableSetOf()) { it.id } }
  val upToDatePages =
    remember(syncedTemplates, publishableIds) {
      syncedTemplates.filter { it.id !in publishableIds }
    }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    PublishStatusBanner(syncState = syncState)

    SettingsSectionCard {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Custom & Synced Coloring Pages",
          style = MaterialTheme.typography.titleLarge,
          color = IndigoDeep,
          modifier = Modifier.weight(1f),
        )
      }

      if (publishableTemplates.isNotEmpty()) {
        Button(
          onClick = { onPublishAll(publishableTemplates) },
          enabled = !syncState.isPublishing && !syncState.isSyncing,
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_publish_all_button"),
          shape = RoundedCornerShape(14.dp),
          contentPadding = PaddingValues(horizontal = 12.dp),
        ) {
          if (syncState.isPublishingAll && syncState.publishingTemplateId != null) {
            CircularProgressIndicator(
              modifier = Modifier.size(16.dp),
              strokeWidth = 2.dp,
              color = Color.White,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = syncState.publishProgressText.ifBlank { "Publishing…" },
              maxLines = 1,
              softWrap = false,
            )
          } else {
            Icon(
              Icons.Filled.CloudUpload,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "${stringResource(R.string.publish_all)} (${publishableTemplates.size})",
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      if (publishableTemplates.isEmpty() && upToDatePages.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = Color(0xFFF8FAFC),
          border = BorderStroke(1.dp, BorderSoft),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text =
              "No edited, custom, or synced pages yet. Edit any page or draw a new one from the home gallery, then push or sync it from Admin.",
            style = MaterialTheme.typography.bodyMedium,
            color = SlateMuted,
            modifier = Modifier.padding(14.dp),
          )
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          publishableTemplates.forEach { tpl ->
            val cleanId =
              if (tpl.id.startsWith("custom_")) {
                PageExportEngine.sanitizePageId(tpl.title).ifBlank { tpl.id }
              } else {
                tpl.id
              }
            val isThisRowPublishing =
              syncState.isPublishing &&
                (syncState.publishingTemplateId == tpl.id ||
                  syncState.publishingTemplateId == cleanId ||
                  (syncState.publishingTemplateId == null && !syncState.isPublishingAll))
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = Color(0xFFF8FAFC),
              border = BorderStroke(1.dp, BorderSoft),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Box(
                  modifier =
                    Modifier.size(48.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .background(Color.White),
                ) {
                  PixelPreviewCanvas(
                    template = tpl,
                    mode = PreviewRenderMode.FULL_COLOR,
                    modifier = Modifier.fillMaxSize(),
                  )
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = tpl.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = IndigoDeep,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = "$cleanId.colorpop.json • v${tpl.version}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Button(
                  onClick = { onPublishTemplate(tpl) },
                  enabled = !syncState.isPublishing && !syncState.isSyncing,
                  modifier = Modifier.height(42.dp).testTag("admin_publish_page_${tpl.id}"),
                  shape = RoundedCornerShape(12.dp),
                  contentPadding = PaddingValues(horizontal = 12.dp),
                ) {
                  if (isThisRowPublishing) {
                    CircularProgressIndicator(
                      modifier = Modifier.size(16.dp),
                      strokeWidth = 2.dp,
                      color = Color.White,
                    )
                  } else {
                    Icon(
                      Icons.Filled.CloudUpload,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Publish", maxLines = 1, softWrap = false)
                  }
                }
              }
            }
          }

          upToDatePages.forEach { tpl ->
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = EmeraldSuccess.copy(alpha = 0.08f),
              border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.25f)),
              modifier = Modifier.fillMaxWidth().testTag("admin_uptodate_page_${tpl.id}"),
            ) {
              Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Box(
                  modifier =
                    Modifier.size(48.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .background(Color.White),
                ) {
                  PixelPreviewCanvas(
                    template = tpl,
                    mode = PreviewRenderMode.FULL_COLOR,
                    modifier = Modifier.fillMaxSize(),
                  )
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = tpl.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = IndigoDeep,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = "${tpl.id}.colorpop.json • v${tpl.version}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = EmeraldSuccess.copy(alpha = 0.16f),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.CheckCircle,
                      contentDescription = null,
                      tint = EmeraldSuccess,
                      modifier = Modifier.size(15.dp),
                    )
                    Text(
                      text = "Up to date",
                      style = MaterialTheme.typography.labelMedium,
                      color = EmeraldSuccess,
                      maxLines = 1,
                      softWrap = false,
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
}

@Composable
fun SyncStatusCard(syncState: SyncSettingsUiState) {
  val clipboardManager = LocalClipboardManager.current
  val syncDisplay =
    syncState.lastSyncStatus.ifBlank {
      "Not synced yet (${syncState.syncedCount} page(s), ${syncState.syncedLevelsCount} level(s), ${syncState.syncedQuestionsCount} question(s) cached)"
    }
  val hasAnyCached =
    syncState.syncedCount > 0 || syncState.syncedLevelsCount > 0 || syncState.syncedQuestionsCount > 0
  val pendingSummaryText =
    if (syncState.totalPendingPushCount > 0) {
      "${syncState.pendingLevelsCount} level(s), ${syncState.pendingQuestionsCount} question(s), ${syncState.pendingPagesCount} page(s)"
    } else {
      "0 local items waiting to push"
    }
  val fullStatusCopyText =
    buildString {
      append("Sync: ")
      append(syncDisplay)
      append("\nTo push: ")
      append(pendingSummaryText)
      if (hasAnyCached && syncState.lastSyncStatus.isNotBlank()) {
        append("\nCached offline: ")
        append(syncState.syncedCount)
        append(" page(s)")
        if (syncState.syncedLevelsCount > 0) {
          append(", ")
          append(syncState.syncedLevelsCount)
          append(" level(s)")
        }
        if (syncState.syncedQuestionsCount > 0) {
          append(", ")
          append(syncState.syncedQuestionsCount)
          append(" question(s)")
        }
      }
      if (syncState.lastPublishStatus.isNotBlank()) {
        append("\nPublish: ")
        append(syncState.lastPublishStatus)
      }
    }
  val isSyncError =
    syncState.lastSyncStatus.contains("failed", ignoreCase = true) ||
      syncState.lastSyncStatus.contains("error", ignoreCase = true) ||
      syncState.lastSyncStatus.contains("HTTP 4", ignoreCase = true) ||
      syncState.lastSyncStatus.contains("HTTP 5", ignoreCase = true)
  val isError = isSyncError || syncState.lastPublishIsError

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = if (isError) Color(0xFFFEF2F2) else Color.White,
    border =
      BorderStroke(
        width = 1.5.dp,
        color = if (isError) CoralError.copy(alpha = 0.4f) else BorderSoft,
      ),
    modifier = Modifier.fillMaxWidth().testTag("admin_status_card"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Status",
          style = MaterialTheme.typography.titleMedium,
          color = if (isError) CoralError else IndigoDeep,
        )
        TextButton(
          onClick = { clipboardManager.setText(AnnotatedString(fullStatusCopyText)) },
          modifier = Modifier.testTag("admin_copy_status_button"),
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.ContentCopy,
            contentDescription = null,
            modifier = Modifier.size(15.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(stringResource(R.string.copy_status))
        }
      }

      SelectionContainer {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Sync: $syncDisplay",
            style = MaterialTheme.typography.bodySmall,
            color = if (isSyncError) CoralError else SlateInk,
          )
          Text(
            text = "To push: $pendingSummaryText",
            style = MaterialTheme.typography.bodySmall,
            color = if (syncState.totalPendingPushCount > 0) IndigoDeep else SlateMuted,
            fontWeight = if (syncState.totalPendingPushCount > 0) FontWeight.SemiBold else FontWeight.Normal,
          )
          if (hasAnyCached && syncState.lastSyncStatus.isNotBlank()) {
            val cachedLvlPart =
              if (syncState.syncedLevelsCount > 0) ", ${syncState.syncedLevelsCount} level(s)" else ""
            val cachedQPart =
              if (syncState.syncedQuestionsCount > 0) {
                ", ${syncState.syncedQuestionsCount} question(s)"
              } else {
                ""
              }
            Text(
              text = "Cached offline: ${syncState.syncedCount} page(s)$cachedLvlPart$cachedQPart",
              style = MaterialTheme.typography.bodySmall,
              color = IndigoPrimary,
            )
          }
          if (syncState.lastPublishStatus.isNotBlank()) {
            Text(
              text = "Publish: ${syncState.lastPublishStatus}",
              style = MaterialTheme.typography.bodySmall,
              color = if (syncState.lastPublishIsError) CoralError else SlateInk,
            )
          }
        }
      }
    }
  }
}
