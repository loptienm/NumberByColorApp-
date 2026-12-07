package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.QuestionExportEngine
import com.example.model.ChallengeMode
import com.example.model.CustomEducationLevel
import com.example.model.CustomQuestion
import com.example.model.PracticeTopic
import com.example.model.QuestionTypePreset
import com.example.model.safeTruncateForEmoji
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.IndigoDeep
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.MarigoldAccent
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SlateMuted

private val QUICK_CLUE_TOKENS =
  listOf("?", "⭐", "🍎", "🐞", "🐸", "🐶", "🐱", "🦋", "+", "−", "×", "÷", "=")

private val QUICK_ANSWER_EMOJIS =
  listOf("⭐", "🌙", "🍎", "🍌", "🐞", "🐸", "🐶", "🐱", "🦋", "❤️", "☀️", "🌈", "🔴", "🔵", "🟢", "🟡", "🔺", "🟩")

private val CLUE_OPERATORS = setOf("?", "_", "+", "−", "-", "×", "*", "÷", "/", "=")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomQuestionsAdminSection(
  questions: List<CustomQuestion>,
  syncState: SyncSettingsUiState,
  onCreateNew: () -> Unit,
  onEditQuestion: (CustomQuestion) -> Unit,
  onDeleteOrRevertQuestion: (String) -> Unit,
  onPublishQuestion: (CustomQuestion) -> Unit,
  onPublishAllQuestions: (List<CustomQuestion>) -> Unit,
  customLevels: List<CustomEducationLevel> = emptyList(),
) {
  val publishableQuestions = remember(questions) { questions.filter { it.isCustom } }
  val upToDateQuestions = remember(questions) { questions.filter { !it.isCustom && it.isSyncedOfficial } }
  val levelNamesById = remember(customLevels) { customLevels.associate { it.id to it.name } }

  fun formatAssignedLevels(q: CustomQuestion): String {
    val builtIn = q.levels.map { it.label }
    val topics = q.topics.map { it.label }
    val custom = q.customLevelIds.map { id -> levelNamesById[id] ?: id }
    return (builtIn + topics + custom).joinToString(", ").ifEmpty { "Pre-K" }
  }

  Column(modifier = Modifier.fillMaxWidth()) {
    Text(
      text = stringResource(R.string.custom_questions_title),
      style = MaterialTheme.typography.titleLarge,
      color = IndigoDeep,
    )
    Spacer(modifier = Modifier.height(8.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      OutlinedButton(
        onClick = onCreateNew,
        modifier = Modifier.weight(1f).height(48.dp).testTag("admin_new_question_button"),
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 12.dp),
      ) {
        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = stringResource(R.string.new_question),
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis,
        )
      }

      if (publishableQuestions.isNotEmpty()) {
        Button(
          onClick = { onPublishAllQuestions(publishableQuestions) },
          enabled = !syncState.isPublishing && !syncState.isSyncing,
          modifier =
            Modifier.weight(1f).height(48.dp).testTag("admin_publish_all_questions_button"),
          shape = RoundedCornerShape(14.dp),
          contentPadding = PaddingValues(horizontal = 12.dp),
        ) {
          if (syncState.isPublishingAll && syncState.publishingQuestionId != null) {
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
            Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Publish Qs (${publishableQuestions.size})",
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    if (publishableQuestions.isEmpty() && upToDateQuestions.isEmpty()) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, BorderSoft),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "No custom questions yet. Tap \"New Question\" to add personalized spelling, math, or trivia questions and publish them to GitHub.",
          style = MaterialTheme.typography.bodyMedium,
          color = SlateMuted,
          modifier = Modifier.padding(14.dp),
        )
      }
    } else {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        publishableQuestions.forEach { q ->
          val cleanId = QuestionExportEngine.resolvePublishQuestionId(q)
          val isThisPublishing =
            syncState.isPublishing &&
              (syncState.publishingQuestionId == q.id || syncState.publishingQuestionId == cleanId)
          val clueSummary =
            if (q.clueItems.isNotEmpty()) {
              CustomQuestion.formatClueTokens(q.clueItems, q.isSentence)
            } else {
              ""
            }
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, BorderSoft),
            modifier = Modifier.fillMaxWidth().testTag("admin_custom_question_${q.id}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = q.prompt,
                  style = MaterialTheme.typography.titleMedium,
                  color = IndigoDeep,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                if (clueSummary.isNotEmpty()) {
                  Text(
                    text = clueSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                val typeBadge = q.questionType.trim().takeIf { it.isNotEmpty() && !it.equals(q.prompt.trim(), ignoreCase = true) }
                val metaPrefix = if (typeBadge != null) "$typeBadge • ${formatAssignedLevels(q)}" else formatAssignedLevels(q)
                Text(
                  text = "$metaPrefix • Answer: ${q.correctAnswer}",
                  style = MaterialTheme.typography.bodySmall,
                  color = SlateMuted,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }

              IconButton(
                onClick = { onEditQuestion(q) },
                modifier = Modifier.size(40.dp).testTag("admin_edit_question_${q.id}"),
              ) {
                Icon(
                  Icons.Filled.Edit,
                  contentDescription = "Edit question",
                  tint = IndigoPrimary,
                  modifier = Modifier.size(18.dp),
                )
              }

              IconButton(
                onClick = { onDeleteOrRevertQuestion(q.id) },
                modifier = Modifier.size(40.dp).testTag("admin_delete_question_${q.id}"),
              ) {
                Icon(
                  Icons.Filled.Delete,
                  contentDescription = "Delete question",
                  tint = CoralError,
                  modifier = Modifier.size(18.dp),
                )
              }

              Button(
                onClick = { onPublishQuestion(q) },
                enabled = !syncState.isPublishing && !syncState.isSyncing,
                modifier = Modifier.height(40.dp).testTag("admin_publish_question_${q.id}"),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp),
              ) {
                if (isThisPublishing) {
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
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Publish", maxLines = 1, softWrap = false)
                }
              }
            }
          }
        }

        upToDateQuestions.forEach { q ->
          val clueSummary =
            if (q.clueItems.isNotEmpty()) {
              CustomQuestion.formatClueTokens(q.clueItems, q.isSentence)
            } else {
              ""
            }
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = EmeraldSuccess.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth().testTag("admin_uptodate_question_${q.id}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = q.prompt,
                  style = MaterialTheme.typography.titleMedium,
                  color = IndigoDeep,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                if (clueSummary.isNotEmpty()) {
                  Text(
                    text = clueSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                val syncedTypeBadge = q.questionType.trim().takeIf { it.isNotEmpty() && !it.equals(q.prompt.trim(), ignoreCase = true) }
                val syncedMetaPrefix = if (syncedTypeBadge != null) "$syncedTypeBadge • ${formatAssignedLevels(q)}" else formatAssignedLevels(q)
                Text(
                  text = "$syncedMetaPrefix • Answer: ${q.correctAnswer}",
                  style = MaterialTheme.typography.bodySmall,
                  color = SlateMuted,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              IconButton(
                onClick = { onEditQuestion(q) },
                modifier = Modifier.size(40.dp).testTag("admin_edit_synced_question_${q.id}"),
              ) {
                Icon(
                  Icons.Filled.Edit,
                  contentDescription = "Edit synced question",
                  tint = IndigoPrimary,
                  modifier = Modifier.size(18.dp),
                )
              }
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = EmeraldSuccess.copy(alpha = 0.16f),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = EmeraldSuccess,
                    modifier = Modifier.size(14.dp),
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

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CustomQuestionEditorDialog(
  initialQuestion: CustomQuestion?,
  defaultMode: ChallengeMode,
  onSave: (question: CustomQuestion, editingExisting: CustomQuestion?) -> Unit,
  onDismiss: () -> Unit,
  customLevels: List<CustomEducationLevel> = emptyList(),
  defaultCustomLevelId: String? = null,
  existingQuestionTypes: List<String> = emptyList(),
) {
  val starterMode = if (defaultMode == ChallengeMode.OFF) ChallengeMode.PRE_K else defaultMode
  val initialType =
    remember(initialQuestion) {
      initialQuestion?.questionType?.trim()?.takeIf { it.isNotEmpty() }
        ?: initialQuestion?.prompt?.let { QuestionTypePreset.fromLabelOrPrompt(it)?.label }
        ?: ""
    }
  val customSavedTypes =
    remember(existingQuestionTypes, initialType) {
      val presetLabels = QuestionTypePreset.entries.map { it.label.lowercase() }.toSet()
      (existingQuestionTypes + listOfNotNull(initialType.takeIf { it.isNotBlank() }))
        .map { it.trim() }
        .filter { it.isNotEmpty() && it.lowercase() !in presetLabels }
        .distinctBy { it.lowercase() }
    }

  var questionTypeExpanded by remember { mutableStateOf(false) }
  var selectedQuestionType by remember(initialQuestion) { mutableStateOf(initialType) }
  var isAddingCustomType by remember(initialQuestion) { mutableStateOf(false) }
  var customTypeInput by remember(initialQuestion) { mutableStateOf("") }
  var prompt by remember(initialQuestion) { mutableStateOf(initialQuestion?.prompt.orEmpty()) }
  var promptManuallyEdited by remember(initialQuestion) {
    mutableStateOf(
      initialQuestion != null &&
        initialQuestion.prompt.isNotBlank() &&
        QuestionTypePreset.fromLabelOrPrompt(initialQuestion.prompt) == null
    )
  }
  var isSentence by remember(initialQuestion) { mutableStateOf(initialQuestion?.isSentence ?: false) }
  val initialClueText =
    remember(initialQuestion) {
      if (initialQuestion != null) {
        CustomQuestion.formatClueTokens(initialQuestion.clueItems, initialQuestion.isSentence)
      } else {
        ""
      }
    }
  var clueField by remember(initialQuestion) {
    mutableStateOf(
      TextFieldValue(text = initialClueText, selection = TextRange(initialClueText.length))
    )
  }
  val clueText = clueField.text
  val initialCorrect = initialQuestion?.correctAnswer.orEmpty()
  val initialWrong1 = initialQuestion?.wrongAnswers?.getOrNull(0).orEmpty()
  val initialWrong2 = initialQuestion?.wrongAnswers?.getOrNull(1).orEmpty()
  val initialWrong3 = initialQuestion?.wrongAnswers?.getOrNull(2).orEmpty()

  var correctField by remember(initialQuestion) {
    mutableStateOf(TextFieldValue(initialCorrect, TextRange(initialCorrect.length)))
  }
  var wrong1Field by remember(initialQuestion) {
    mutableStateOf(TextFieldValue(initialWrong1, TextRange(initialWrong1.length)))
  }
  var wrong2Field by remember(initialQuestion) {
    mutableStateOf(TextFieldValue(initialWrong2, TextRange(initialWrong2.length)))
  }
  var wrong3Field by remember(initialQuestion) {
    mutableStateOf(TextFieldValue(initialWrong3, TextRange(initialWrong3.length)))
  }
  var activeAnswerTarget by remember { mutableIntStateOf(0) }
  var selectedTopics by remember(initialQuestion) {
    mutableStateOf(initialQuestion?.topics ?: emptySet())
  }
  var selectedCustomLevels by remember(initialQuestion, defaultCustomLevelId) {
    mutableStateOf(
      initialQuestion?.customLevelIds
        ?: if (!defaultCustomLevelId.isNullOrBlank()) setOf(defaultCustomLevelId) else emptySet()
    )
  }
  var selectedLevels by remember(initialQuestion, defaultCustomLevelId) {
    mutableStateOf(
      initialQuestion?.levels?.filter { it != ChallengeMode.OFF }?.toSet()
        ?: if (!defaultCustomLevelId.isNullOrBlank()) emptySet() else setOf(starterMode)
    )
  }
  var showLevelPickerDialog by remember { mutableStateOf(false) }
  val customNamesById = remember(customLevels) { customLevels.associate { it.id to it.name } }
  val assignedLevelLabels =
    remember(selectedLevels, selectedTopics, selectedCustomLevels, customNamesById) {
      selectedLevels.map { it.label } +
        selectedTopics.map { it.label } +
        selectedCustomLevels.map { id -> customNamesById[id] ?: id }
    }
  var validationError by remember { mutableStateOf<String?>(null) }
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current
  val (clueFocus, correctFocus, wrong1Focus, wrong2Focus, wrong3Focus) =
    remember { FocusRequester.createRefs() }

  val activePreset = remember(selectedQuestionType) {
    QuestionTypePreset.fromLabelOrPrompt(selectedQuestionType)
  }
  val parsedClueTokens =
    remember(clueText, isSentence) { CustomQuestion.parseClueTokens(clueText, isSentence) }
  val answerEmojiOptions =
    remember(parsedClueTokens) {
      val clueEmojis =
        parsedClueTokens.filter { tok ->
          tok !in CLUE_OPERATORS && tok.any { ch -> ch.code > 127 || !ch.isLetterOrDigit() }
        }
      (clueEmojis + QUICK_ANSWER_EMOJIS).distinct()
    }

  fun insertEmojiIntoAnswer(targetIndex: Int, emoji: String) {
    fun insertInto(field: TextFieldValue): TextFieldValue {
      val start = field.selection.start.coerceIn(0, field.text.length)
      val end = field.selection.end.coerceIn(start, field.text.length)
      val nextText = field.text.substring(0, start) + emoji + field.text.substring(end)
      if (nextText.length > 60) return field
      val cursor = start + emoji.length
      return TextFieldValue(text = nextText, selection = TextRange(cursor))
    }
    when (targetIndex) {
      0 -> correctField = insertInto(correctField)
      1 -> wrong1Field = insertInto(wrong1Field)
      2 -> wrong2Field = insertInto(wrong2Field)
      3 -> wrong3Field = insertInto(wrong3Field)
    }
    validationError = null
  }

  Box(modifier = Modifier.fillMaxSize()) {
    BackHandler(enabled = !showLevelPickerDialog, onBack = onDismiss)
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(Color.Black.copy(alpha = 0.54f))
          .pointerInput(Unit) { detectTapGestures(onTap = { onDismiss() }) },
    )
    Box(
      modifier =
        Modifier.fillMaxSize()
          .safeDrawingPadding()
          .padding(horizontal = 16.dp, vertical = 12.dp),
      contentAlignment = Alignment.Center,
    ) {
      Surface(
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 500.dp)
            .pointerInput(Unit) { detectTapGestures {} }
            .testTag("custom_question_editor_dialog"),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(3.dp, BorderSoft),
      ) {
      Column(modifier = Modifier.padding(18.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = if (initialQuestion == null) "Create Custom Question" else "Edit Question",
            style = MaterialTheme.typography.headlineSmall,
            color = IndigoDeep,
          )
          IconButton(onClick = onDismiss, modifier = Modifier.size(44.dp)) {
            Icon(Icons.Filled.Close, contentDescription = "Close")
          }
        }

        Column(
          modifier =
            Modifier.fillMaxWidth()
              .weight(1f, fill = false)
              .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            onClick = { showLevelPickerDialog = true },
            shape = RoundedCornerShape(14.dp),
            color = IndigoContainer.copy(alpha = 0.28f),
            border = BorderStroke(1.dp, BorderSoft),
            modifier = Modifier.fillMaxWidth().testTag("question_levels_picker_button"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Tune,
                contentDescription = null,
                tint = IndigoPrimary,
                modifier = Modifier.size(20.dp),
              )
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = "Assign Levels & Topics (${assignedLevelLabels.size})",
                  style = MaterialTheme.typography.labelLarge,
                  color = IndigoDeep,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = assignedLevelLabels.joinToString(" • ").ifEmpty { "Pre-K" },
                  style = MaterialTheme.typography.bodySmall,
                  color = SlateInk,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.testTag("question_levels_summary"),
                )
              }
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.White,
                border = BorderStroke(1.dp, BorderSoft),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                  Text(
                    text = "Choose",
                    style = MaterialTheme.typography.labelSmall,
                    color = IndigoPrimary,
                    fontWeight = FontWeight.SemiBold,
                  )
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Choose levels and topics",
                    tint = IndigoPrimary,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }
            }
          }

          ExposedDropdownMenuBox(
            expanded = questionTypeExpanded,
            onExpandedChange = { questionTypeExpanded = !questionTypeExpanded },
            modifier = Modifier.fillMaxWidth(),
          ) {
            OutlinedTextField(
              value =
                when {
                  isAddingCustomType -> customTypeInput.ifBlank { "Custom question type…" }
                  selectedQuestionType.isNotBlank() -> selectedQuestionType
                  else -> "Choose preset or add custom type…"
                },
              onValueChange = {},
              readOnly = true,
              singleLine = true,
              label = { Text("Question Type (for grouping & quick fill)") },
              trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = questionTypeExpanded)
              },
              shape = RoundedCornerShape(14.dp),
              modifier =
                Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                  .fillMaxWidth()
                  .testTag("question_type_dropdown"),
            )

            ExposedDropdownMenu(
              expanded = questionTypeExpanded,
              onDismissRequest = { questionTypeExpanded = false },
              containerColor = Color.White,
            ) {
              QuestionTypePreset.entries.forEach { preset ->
                val isSelected =
                  !isAddingCustomType && selectedQuestionType.equals(preset.label, ignoreCase = true)
                DropdownMenuItem(
                  text = { Text(preset.label, color = if (isSelected) IndigoPrimary else SlateInk) },
                  trailingIcon =
                    if (isSelected) {
                      { Icon(Icons.Filled.Check, contentDescription = null, tint = IndigoPrimary) }
                    } else null,
                  onClick = {
                    selectedQuestionType = preset.label
                    isAddingCustomType = false
                    questionTypeExpanded = false
                    if (!promptManuallyEdited || prompt.isBlank() || QuestionTypePreset.fromLabelOrPrompt(prompt) != null) {
                      prompt = preset.defaultPrompt
                      promptManuallyEdited = false
                    }
                    isSentence = preset.defaultIsSentence
                    validationError = null
                  },
                  modifier = Modifier.testTag("question_type_option_${preset.key}"),
                )
              }

              if (customSavedTypes.isNotEmpty()) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = BorderSoft)
                customSavedTypes.forEachIndexed { idx, savedType ->
                  val isSelected =
                    !isAddingCustomType && selectedQuestionType.equals(savedType, ignoreCase = true)
                  DropdownMenuItem(
                    text = { Text(savedType, color = if (isSelected) IndigoPrimary else SlateInk) },
                    trailingIcon =
                      if (isSelected) {
                        { Icon(Icons.Filled.Check, contentDescription = null, tint = IndigoPrimary) }
                      } else null,
                    onClick = {
                      selectedQuestionType = savedType
                      isAddingCustomType = false
                      questionTypeExpanded = false
                      if (!promptManuallyEdited || prompt.isBlank()) {
                        prompt = savedType
                        promptManuallyEdited = false
                      }
                      validationError = null
                    },
                    modifier = Modifier.testTag("question_type_saved_$idx"),
                  )
                }
              }

              HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = BorderSoft)
              DropdownMenuItem(
                text = {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(
                      Icons.Filled.Add,
                      contentDescription = null,
                      tint = IndigoPrimary,
                      modifier = Modifier.size(18.dp),
                    )
                    Text(
                      text = "Add custom type…",
                      color = IndigoPrimary,
                      fontWeight = FontWeight.SemiBold,
                    )
                  }
                },
                onClick = {
                  isAddingCustomType = true
                  customTypeInput = ""
                  questionTypeExpanded = false
                },
                modifier = Modifier.testTag("question_type_add_custom_option"),
              )
            }
          }

          if (isAddingCustomType) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedTextField(
                value = customTypeInput,
                onValueChange = {
                  customTypeInput = safeTruncateForEmoji(it, 80)
                  validationError = null
                },
                label = { Text("New Question Type") },
                placeholder = { Text("e.g. Body parts") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions =
                  KeyboardActions(
                    onDone = {
                      val cleanType = customTypeInput.trim()
                      if (cleanType.isNotEmpty()) {
                        selectedQuestionType = cleanType
                        isAddingCustomType = false
                        if (!promptManuallyEdited || prompt.isBlank()) {
                          prompt = cleanType
                          promptManuallyEdited = false
                        }
                      }
                    },
                  ),
                modifier = Modifier.weight(1f).testTag("question_custom_type_input"),
                shape = RoundedCornerShape(14.dp),
              )
              Button(
                onClick = {
                  val cleanType = customTypeInput.trim()
                  if (cleanType.isNotEmpty()) {
                    selectedQuestionType = cleanType
                    isAddingCustomType = false
                    if (!promptManuallyEdited || prompt.isBlank()) {
                      prompt = cleanType
                      promptManuallyEdited = false
                    }
                  }
                },
                modifier = Modifier.height(48.dp).testTag("question_custom_type_confirm"),
                shape = RoundedCornerShape(12.dp),
              ) {
                Text("Use")
              }
            }
          }

          OutlinedTextField(
            value = prompt,
            onValueChange = {
              prompt = safeTruncateForEmoji(it, 180)
              promptManuallyEdited = it.isNotBlank()
              validationError = null
            },
            label = { Text("Question Prompt *") },
            placeholder = { Text(activePreset?.defaultPrompt ?: "e.g. Find the missing letter!") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { clueFocus.requestFocus() }),
            modifier = Modifier.fillMaxWidth().testTag("question_prompt_input"),
            shape = RoundedCornerShape(14.dp),
          )

          OutlinedTextField(
            value = clueField,
            onValueChange = { updated ->
              val safeText = safeTruncateForEmoji(updated.text, 160)
              clueField =
                if (safeText.length == updated.text.length) updated
                else TextFieldValue(safeText, TextRange(safeText.length))
            },
            label = { Text("Visual Clue / Pattern (optional)") },
            placeholder = {
              Text(
                if (isSentence) "Sentence or clue text"
                else activePreset?.clueHint ?: "e.g. ⭐, S, ?, A, R  or  ❤️, 👁️, 👃"
              )
            },
            supportingText = {
              Text(
                if (isSentence) "Shown as a single sentence above the choices"
                else "Separate items with commas or spaces. Use ? for a blank box.",
              )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { correctFocus.requestFocus() }),
            modifier =
              Modifier.fillMaxWidth()
                .focusRequester(clueFocus)
                .testTag("question_clue_input"),
            shape = RoundedCornerShape(14.dp),
          )

          if (!isSentence) {
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              QUICK_CLUE_TOKENS.forEach { token ->
                Surface(
                  onClick = {
                    val trimmed = clueField.text.trimEnd()
                    val nextText =
                      when {
                        trimmed.isEmpty() -> token
                        trimmed.endsWith(",") -> "$trimmed $token"
                        else -> "$trimmed, $token"
                      }
                    if (nextText.length <= 160) {
                      clueField = TextFieldValue(text = nextText, selection = TextRange(nextText.length))
                    }
                  },
                  shape = RoundedCornerShape(10.dp),
                  color = IndigoContainer.copy(alpha = 0.7f),
                  modifier = Modifier.testTag("question_quick_token_$token"),
                ) {
                  Text(
                    text = if (token == "?") "+ [?] Blank" else token,
                    style = MaterialTheme.typography.labelLarge,
                    color = IndigoDeep,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  )
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "Show clue as smaller sentence text",
              style = MaterialTheme.typography.bodyMedium,
              color = SlateInk,
            )
            Switch(
              checked = isSentence,
              onCheckedChange = { isSentence = it },
              modifier = Modifier.testTag("question_sentence_switch"),
            )
          }

          if (parsedClueTokens.isNotEmpty() || prompt.isNotBlank()) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.5.dp, Color(0xFFFCD34D)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier =
                  Modifier.background(
                      Brush.verticalGradient(listOf(Color(0xFFFFFBEB), Color(0xFFFFEDD5)))
                    )
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = prompt.ifBlank { "Live Preview" },
                  style = MaterialTheme.typography.titleSmall,
                  color = SlateInk,
                  textAlign = TextAlign.Center,
                )
                if (parsedClueTokens.isNotEmpty()) {
                  FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    parsedClueTokens.forEach { token ->
                      if (token == "?" || token == "_") {
                        Surface(
                          shape = RoundedCornerShape(10.dp),
                          color = Color.White,
                          border = BorderStroke(2.dp, MarigoldAccent),
                        ) {
                          Text(
                            text = "?",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = MarigoldAccent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                          )
                        }
                      } else {
                        Text(
                          text = token,
                          fontSize = if (isSentence) 16.sp else 22.sp,
                          fontWeight = FontWeight.Bold,
                          color = IndigoPrimary,
                        )
                      }
                    }
                  }
                }
              }
            }
          }

          OutlinedTextField(
            value = correctField,
            onValueChange = { updated ->
              if (updated.text.length <= 60) correctField = updated
              validationError = null
            },
            label = { Text("Correct Answer *") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { wrong1Focus.requestFocus() }),
            trailingIcon = {
              IconButton(
                onClick = { activeAnswerTarget = 0 },
                modifier = Modifier.testTag("question_answer_emoji_target_0"),
              ) {
                Icon(
                  imageVector = Icons.Filled.EmojiEmotions,
                  contentDescription = "Send quick emojis to Correct Answer",
                  tint = if (activeAnswerTarget == 0) IndigoPrimary else SlateMuted,
                )
              }
            },
            modifier =
              Modifier.fillMaxWidth()
                .focusRequester(correctFocus)
                .onFocusChanged { if (it.isFocused) activeAnswerTarget = 0 }
                .testTag("question_correct_input"),
            shape = RoundedCornerShape(14.dp),
          )

          OutlinedTextField(
            value = wrong1Field,
            onValueChange = { updated ->
              if (updated.text.length <= 60) wrong1Field = updated
              validationError = null
            },
            label = { Text("Wrong Choice 1 *") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { wrong2Focus.requestFocus() }),
            trailingIcon = {
              IconButton(
                onClick = { activeAnswerTarget = 1 },
                modifier = Modifier.testTag("question_answer_emoji_target_1"),
              ) {
                Icon(
                  imageVector = Icons.Filled.EmojiEmotions,
                  contentDescription = "Send quick emojis to Wrong Choice 1",
                  tint = if (activeAnswerTarget == 1) IndigoPrimary else SlateMuted,
                )
              }
            },
            modifier =
              Modifier.fillMaxWidth()
                .focusRequester(wrong1Focus)
                .onFocusChanged { if (it.isFocused) activeAnswerTarget = 1 }
                .testTag("question_wrong_1_input"),
            shape = RoundedCornerShape(14.dp),
          )

          OutlinedTextField(
            value = wrong2Field,
            onValueChange = { updated ->
              if (updated.text.length <= 60) wrong2Field = updated
            },
            label = { Text("Wrong Choice 2") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { wrong3Focus.requestFocus() }),
            trailingIcon = {
              IconButton(
                onClick = { activeAnswerTarget = 2 },
                modifier = Modifier.testTag("question_answer_emoji_target_2"),
              ) {
                Icon(
                  imageVector = Icons.Filled.EmojiEmotions,
                  contentDescription = "Send quick emojis to Wrong Choice 2",
                  tint = if (activeAnswerTarget == 2) IndigoPrimary else SlateMuted,
                )
              }
            },
            modifier =
              Modifier.fillMaxWidth()
                .focusRequester(wrong2Focus)
                .onFocusChanged { if (it.isFocused) activeAnswerTarget = 2 }
                .testTag("question_wrong_2_input"),
            shape = RoundedCornerShape(14.dp),
          )

          OutlinedTextField(
            value = wrong3Field,
            onValueChange = { updated ->
              if (updated.text.length <= 60) wrong3Field = updated
            },
            label = { Text("Wrong Choice 3") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions =
              KeyboardActions(
                onDone = {
                  keyboardController?.hide()
                  focusManager.clearFocus(force = true)
                },
              ),
            trailingIcon = {
              IconButton(
                onClick = { activeAnswerTarget = 3 },
                modifier = Modifier.testTag("question_answer_emoji_target_3"),
              ) {
                Icon(
                  imageVector = Icons.Filled.EmojiEmotions,
                  contentDescription = "Send quick emojis to Wrong Choice 3",
                  tint = if (activeAnswerTarget == 3) IndigoPrimary else SlateMuted,
                )
              }
            },
            modifier =
              Modifier.fillMaxWidth()
                .focusRequester(wrong3Focus)
                .onFocusChanged { if (it.isFocused) activeAnswerTarget = 3 }
                .testTag("question_wrong_3_input"),
            shape = RoundedCornerShape(14.dp),
          )

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, BorderSoft),
            modifier = Modifier.fillMaxWidth().testTag("question_emoji_helper_bar"),
          ) {
            Column(
              modifier = Modifier.padding(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = "Emojis →",
                  style = MaterialTheme.typography.labelMedium,
                  color = SlateInk,
                  modifier = Modifier.align(Alignment.CenterVertically),
                )
                listOf("Correct", "Wrong 1", "Wrong 2", "Wrong 3").forEachIndexed { idx, label ->
                  val selected = activeAnswerTarget == idx
                  Surface(
                    onClick = { activeAnswerTarget = idx },
                    shape = RoundedCornerShape(8.dp),
                    color = if (selected) IndigoPrimary else IndigoContainer.copy(alpha = 0.5f),
                    modifier = Modifier.testTag("question_answer_target_chip_$idx"),
                  ) {
                    Text(
                      text = label,
                      style = MaterialTheme.typography.labelSmall,
                      color = if (selected) Color.White else IndigoDeep,
                      maxLines = 1,
                      softWrap = false,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                  }
                }
              }
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                answerEmojiOptions.forEach { emoji ->
                  Surface(
                    onClick = { insertEmojiIntoAnswer(activeAnswerTarget, emoji) },
                    shape = RoundedCornerShape(10.dp),
                    color = IndigoContainer.copy(alpha = 0.7f),
                    modifier = Modifier.testTag("question_answer_emoji_$emoji"),
                  ) {
                    Text(
                      text = emoji,
                      fontSize = 18.sp,
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                  }
                }
              }
            }
          }

          if (validationError != null) {
            Text(
              text = validationError!!,
              style = MaterialTheme.typography.bodySmall,
              color = CoralError,
              modifier = Modifier.testTag("question_validation_error"),
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = onDismiss,
            modifier = Modifier.weight(0.8f).height(48.dp),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 10.dp),
          ) {
            Text(
              text = "Cancel",
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Button(
            onClick = {
              val cleanPrompt = prompt.trim()
              val cleanCorrect = correctField.text.trim()
              val resolvedType =
                (if (isAddingCustomType) customTypeInput.trim() else selectedQuestionType.trim())
                  .ifBlank { QuestionTypePreset.fromLabelOrPrompt(cleanPrompt)?.label.orEmpty() }
              val wrongList =
                listOf(wrong1Field.text, wrong2Field.text, wrong3Field.text)
                  .map { it.trim() }
                  .filter { it.isNotEmpty() && !it.equals(cleanCorrect, ignoreCase = false) }
                  .distinct()

              when {
                cleanPrompt.isEmpty() -> validationError = "Enter a question prompt"
                cleanCorrect.isEmpty() -> validationError = "Enter the correct answer"
                wrongList.isEmpty() -> validationError = "Enter at least 1 wrong choice (different from correct answer)"
                else -> {
                  val draft =
                    CustomQuestion(
                      id = initialQuestion?.id ?: "",
                      prompt = cleanPrompt,
                      clueItems = parsedClueTokens,
                      correctAnswer = cleanCorrect,
                      wrongAnswers = wrongList,
                      levels = selectedLevels,
                      topics = selectedTopics,
                      customLevelIds = selectedCustomLevels,
                      isSentence = isSentence,
                      questionType = resolvedType,
                      version = initialQuestion?.version ?: 1,
                    )
                  onSave(draft, initialQuestion)
                  onDismiss()
                }
              }
            },
            modifier = Modifier.weight(1.3f).height(48.dp).testTag("question_save_button"),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
          ) {
            Text(
              text = if (initialQuestion == null) "Save Question" else "Save Changes",
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
    }

    if (showLevelPickerDialog) {
      QuestionLevelPickerDialog(
        selectedLevels = selectedLevels,
        selectedTopics = selectedTopics,
        selectedCustomLevels = selectedCustomLevels,
        customLevels = customLevels,
        onUpdateSelection = { levels, topics, customIds ->
          selectedLevels = levels
          selectedTopics = topics
          selectedCustomLevels = customIds
        },
        onDismiss = { showLevelPickerDialog = false },
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuestionLevelPickerDialog(
  selectedLevels: Set<ChallengeMode>,
  selectedTopics: Set<PracticeTopic>,
  selectedCustomLevels: Set<String>,
  customLevels: List<CustomEducationLevel>,
  onUpdateSelection: (Set<ChallengeMode>, Set<PracticeTopic>, Set<String>) -> Unit,
  onDismiss: () -> Unit,
) {
  var keepOneHint by remember { mutableStateOf(false) }
  val totalSelected = selectedLevels.size + selectedTopics.size + selectedCustomLevels.size

  BackHandler(onBack = onDismiss)
  Box(modifier = Modifier.fillMaxSize()) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(Color.Black.copy(alpha = 0.54f))
          .pointerInput(Unit) { detectTapGestures(onTap = { onDismiss() }) },
    )
    Box(
      modifier =
        Modifier.fillMaxSize()
          .safeDrawingPadding()
          .padding(horizontal = 16.dp, vertical = 12.dp),
      contentAlignment = Alignment.Center,
    ) {
      Surface(
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 500.dp)
            .pointerInput(Unit) { detectTapGestures {} }
            .testTag("question_level_picker_dialog"),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(3.dp, BorderSoft),
      ) {
      Column(modifier = Modifier.padding(18.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "Assign Levels & Topics",
            style = MaterialTheme.typography.headlineSmall,
            color = IndigoDeep,
          )
          IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Filled.Close, contentDescription = "Close")
          }
        }

        Text(
          text = "Select any mix of preset levels, built-in practice topics, or custom levels.",
          style = MaterialTheme.typography.bodySmall,
          color = SlateMuted,
        )
        Spacer(modifier = Modifier.height(10.dp))

        Column(
          modifier =
            Modifier.fillMaxWidth()
              .weight(1f, fill = false)
              .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = "Preset Levels",
              style = MaterialTheme.typography.labelLarge,
              color = SlateInk,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              listOf(ChallengeMode.PRE_K, ChallengeMode.KINDER, ChallengeMode.OLDER).forEach { mode ->
                val selected = mode in selectedLevels
                FilterChip(
                  selected = selected,
                  onClick = {
                    if (selected && totalSelected <= 1) {
                      keepOneHint = true
                    } else {
                      keepOneHint = false
                      val next = if (selected) selectedLevels - mode else selectedLevels + mode
                      onUpdateSelection(next, selectedTopics, selectedCustomLevels)
                    }
                  },
                  leadingIcon =
                    if (selected) {
                      { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null,
                  label = { Text(mode.label, maxLines = 1) },
                  modifier = Modifier.testTag("question_level_chip_${mode.key}"),
                )
              }
            }
          }

          HorizontalDivider(color = BorderSoft)

          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = "Built-in Practice Topics",
              style = MaterialTheme.typography.labelLarge,
              color = SlateInk,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              PracticeTopic.entries.forEach { topic ->
                val selected = topic in selectedTopics
                FilterChip(
                  selected = selected,
                  onClick = {
                    if (selected && totalSelected <= 1) {
                      keepOneHint = true
                    } else {
                      keepOneHint = false
                      val next = if (selected) selectedTopics - topic else selectedTopics + topic
                      onUpdateSelection(selectedLevels, next, selectedCustomLevels)
                    }
                  },
                  leadingIcon =
                    if (selected) {
                      { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null,
                  label = { Text(topic.label, maxLines = 1) },
                  modifier = Modifier.testTag("question_topic_chip_${topic.key}"),
                )
              }
            }
          }

          if (customLevels.isNotEmpty()) {
            HorizontalDivider(color = BorderSoft)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = "Custom Education Levels",
                style = MaterialTheme.typography.labelLarge,
                color = SlateInk,
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                customLevels.forEach { lvl ->
                  val selected = lvl.id in selectedCustomLevels
                  FilterChip(
                    selected = selected,
                    onClick = {
                      if (selected && totalSelected <= 1) {
                        keepOneHint = true
                      } else {
                        keepOneHint = false
                        val next =
                          if (selected) selectedCustomLevels - lvl.id
                          else selectedCustomLevels + lvl.id
                        onUpdateSelection(selectedLevels, selectedTopics, next)
                      }
                    },
                    leadingIcon =
                      if (selected) {
                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                      } else null,
                    label = { Text(lvl.name, maxLines = 1) },
                    modifier = Modifier.testTag("question_custom_level_chip_${lvl.id}"),
                  )
                }
              }
            }
          }

          if (keepOneHint) {
            Text(
              text = "Keep at least 1 level or topic selected.",
              style = MaterialTheme.typography.bodySmall,
              color = CoralError,
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
          onClick = onDismiss,
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("question_level_picker_done"),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
        ) {
          Text("Done ($totalSelected selected)", maxLines = 1, softWrap = false)
        }
      }
    }
  }
  }
}
