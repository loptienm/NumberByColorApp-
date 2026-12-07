package com.example.engine

import com.example.model.ChallengeMode
import com.example.model.CustomQuestion
import com.example.model.PracticeTopic
import com.example.model.safeTruncateForEmoji
import java.security.MessageDigest
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject

object QuestionExportEngine {

  const val FORMAT_MARKER = "colorpop-questions"
  private const val LEGACY_FORMAT_MARKER = "colorpop-question"
  private const val SCHEMA_VERSION = 2

  fun sanitizeQuestionId(raw: String): String =
    raw.trim().lowercase().replace(Regex("[^a-z0-9_-]+"), "_").trim('_').take(56)

  private fun shortHexHash(seed: String): String {
    return try {
      val digest = MessageDigest.getInstance("SHA-256").digest(seed.toByteArray(Charsets.UTF_8))
      buildString(6) {
        for (i in 0 until 3) {
          val hex = (digest[i].toInt() and 0xFF).toString(16).padStart(2, '0')
          append(hex)
        }
      }
    } catch (_: Throwable) {
      (seed.hashCode().toUInt().toString(16)).padStart(6, '0').take(6)
    }
  }

  /**
   * Builds a human-readable, collision-free question ID (used both locally and as the GitHub
   * `<id>.question.json` filename) by combining prompt/type, answer/clue slug, and a short 6-hex
   * hash so multiple questions with the same prompt preset never overwrite each other.
   */
  fun buildUniqueQuestionId(
    question: CustomQuestion,
    existingIds: Set<String> = emptySet(),
    suffixSeed: String = UUID.randomUUID().toString(),
  ): String {
    val promptSlug =
      sanitizeQuestionId(question.prompt.ifBlank { question.effectiveQuestionType() }).take(22).trim('_')
    val answerSlug = sanitizeQuestionId(question.correctAnswer).take(14).trim('_')
    val clueSlug =
      if (answerSlug.isBlank()) {
        sanitizeQuestionId(question.clueItems.joinToString("_")).take(14).trim('_')
      } else {
        ""
      }
    val readableBase =
      listOf(promptSlug, answerSlug, clueSlug)
        .filter { it.isNotBlank() }
        .joinToString("_")
        .ifBlank { "question" }
        .take(38)
        .trim('_')

    val contentBasis =
      listOf(
        question.prompt.trim(),
        question.clueItems.joinToString(","),
        question.correctAnswer.trim(),
        question.wrongAnswers.joinToString(","),
      ).joinToString("|")

    var attempt = 0
    while (true) {
      val hash = shortHexHash("$contentBasis|$suffixSeed|$attempt")
      val candidate = "${readableBase}_$hash".take(56).trim('_')
      if (candidate !in existingIds) {
        return candidate
      }
      attempt++
    }
  }

  /**
   * Preserves existing non-legacy question IDs (so edits bump version on the same GitHub file)
   * while assigning unique content-scoped IDs to legacy `q_...` or blank drafts instead of
   * collapsing them onto `sanitizeQuestionId(prompt)`.
   */
  fun resolvePublishQuestionId(
    question: CustomQuestion,
    existingIds: Set<String> = emptySet(),
  ): String {
    val rawId = question.id.trim()
    if (rawId.isNotBlank() && !rawId.startsWith("q_")) {
      val cleaned = sanitizeQuestionId(rawId)
      if (cleaned.isNotBlank()) return cleaned
    }
    val legacySeed =
      listOf(
        rawId,
        question.clueItems.joinToString(","),
        question.wrongAnswers.joinToString(","),
        question.levels.joinToString(",") { it.key },
        question.topics.joinToString(",") { it.key },
        question.customLevelIds.joinToString(","),
      ).joinToString("|")
    return buildUniqueQuestionId(
      question = question,
      existingIds = existingIds,
      suffixSeed = legacySeed,
    )
  }

  fun isQuestionJson(rawJson: String): Boolean {
    val trimmed = rawJson.trimStart()
    if (!trimmed.startsWith("{")) return false
    return try {
      val root = JSONObject(trimmed)
      val fmt = root.optString("format", "")
      fmt == FORMAT_MARKER ||
        fmt == LEGACY_FORMAT_MARKER ||
        root.optJSONObject("questions") != null ||
        (root.has("prompt") &&
          (root.optJSONObject("answers") != null ||
            (root.has("correctAnswer") && root.has("wrongAnswers"))))
    } catch (_: Throwable) {
      false
    }
  }

  private fun questionToEntryJson(question: CustomQuestion): JSONObject =
    JSONObject().apply {
      if (question.id.isNotBlank()) {
        put("id", question.id)
      }
      put("version", question.version.coerceAtLeast(1))
      put("prompt", safeTruncateForEmoji(question.prompt.trim(), 180))
      put(
        "clueItems",
        JSONArray().apply {
          question.clueItems.forEach { token -> put(safeTruncateForEmoji(token.trim(), 60)) }
        },
      )
      put("isSentence", question.isSentence)

      val levelArr = JSONArray()
      val effectiveLevels =
        if (question.levels.isEmpty() && question.topics.isEmpty() && question.customLevelIds.isEmpty()) {
          listOf(ChallengeMode.PRE_K)
        } else {
          question.levels.filter { it != ChallengeMode.OFF }
        }
      effectiveLevels.forEach { mode -> levelArr.put(mode.key) }
      put("levels", levelArr)

      if (question.topics.isNotEmpty()) {
        val topicsArr = JSONArray()
        question.topics.forEach { topic -> topicsArr.put(topic.key) }
        put("topics", topicsArr)
      }

      if (question.customLevelIds.isNotEmpty()) {
        val customArr = JSONArray()
        question.customLevelIds
          .map { it.trim() }
          .filter { it.isNotEmpty() }
          .distinct()
          .forEach { customArr.put(it) }
        put("customLevels", customArr)
      }

      val cleanCorrect = safeTruncateForEmoji(question.correctAnswer.trim(), 60)
      val wrongArr =
        JSONArray().apply {
          question.wrongAnswers
            .map { safeTruncateForEmoji(it.trim(), 60) }
            .filter { it.isNotEmpty() && it != cleanCorrect }
            .distinct()
            .take(3)
            .forEach { put(it) }
        }
      put(
        "answers",
        JSONObject().apply {
          put("correct", cleanCorrect)
          put("wrong", wrongArr)
        },
      )
    }

  fun encodeQuestionsToJson(questions: List<CustomQuestion>): String {
    val root = JSONObject()
    root.put("format", FORMAT_MARKER)
    root.put("schemaVersion", SCHEMA_VERSION)

    val byType = linkedMapOf<String, MutableList<CustomQuestion>>()
    questions.forEach { q ->
      val typeKey = safeTruncateForEmoji(q.effectiveQuestionType(), 80).ifBlank { "Custom" }
      byType.getOrPut(typeKey) { mutableListOf() }.add(q)
    }

    val questionsDict = JSONObject()
    byType.forEach { (typeKey, list) ->
      val arr = JSONArray()
      list.forEach { q -> arr.put(questionToEntryJson(q)) }
      questionsDict.put(typeKey, arr)
    }
    root.put("questions", questionsDict)
    return root.toString(2)
  }

  fun encodeQuestionToJson(question: CustomQuestion): String =
    encodeQuestionsToJson(listOf(question))

  private fun decodeSingleQuestionObject(
    obj: JSONObject,
    typeFromGroup: String?,
    newId: String?,
    isSyncedOfficial: Boolean,
    preserveEmbeddedId: Boolean,
    fallbackSeq: Int,
  ): CustomQuestion? {
    val prompt = safeTruncateForEmoji(obj.optString("prompt", "").trim(), 180)
    val answersObj = obj.optJSONObject("answers")
    val rawCorrect =
      answersObj?.optString("correct", "")?.ifBlank { null } ?: obj.optString("correctAnswer", "")
    val correctAnswer = safeTruncateForEmoji(rawCorrect.trim(), 60)
    if (prompt.isEmpty() || correctAnswer.isEmpty()) return null

    val wrongArr = answersObj?.optJSONArray("wrong") ?: obj.optJSONArray("wrongAnswers") ?: return null
    val wrongAnswers =
      buildList {
        for (i in 0 until wrongArr.length()) {
          val opt = safeTruncateForEmoji(wrongArr.optString(i, "").trim(), 60)
          if (opt.isNotEmpty() && opt != correctAnswer && opt !in this) {
            add(opt)
          }
          if (size >= 3) break
        }
      }
    if (wrongAnswers.isEmpty()) return null

    val clueArr = obj.optJSONArray("clueItems")
    val clueItems =
      if (clueArr != null) {
        buildList {
          for (i in 0 until clueArr.length()) {
            val item = safeTruncateForEmoji(clueArr.optString(i, "").trim(), 60)
            if (item.isNotEmpty()) add(item)
          }
        }
      } else {
        emptyList()
      }

    val customLevelsArr = obj.optJSONArray("customLevels")
    val customLevelIds =
      if (customLevelsArr != null) {
        buildSet {
          for (i in 0 until customLevelsArr.length()) {
            val cid = customLevelsArr.optString(i, "").trim()
            if (cid.isNotEmpty()) add(cid)
          }
        }
      } else {
        emptySet()
      }

    val topicsArr = obj.optJSONArray("topics")
    val parsedTopics =
      if (topicsArr != null) {
        buildSet {
          for (i in 0 until topicsArr.length()) {
            val key = topicsArr.optString(i, "").trim()
            PracticeTopic.fromKey(key)?.let(::add)
          }
        }
      } else {
        emptySet()
      }

    val levelsArr = obj.optJSONArray("levels")
    val parsedLevels =
      if (levelsArr != null) {
        buildSet {
          for (i in 0 until levelsArr.length()) {
            val key = levelsArr.optString(i, "").trim()
            val mode = ChallengeMode.entries.firstOrNull { it.key == key && it != ChallengeMode.OFF }
            if (mode != null) add(mode)
          }
        }
      } else {
        emptySet()
      }
    val levels =
      if (parsedLevels.isEmpty() && parsedTopics.isEmpty() && customLevelIds.isEmpty()) {
        setOf(ChallengeMode.PRE_K)
      } else {
        parsedLevels
      }

    val isSentence = obj.optBoolean("isSentence", false)
    val qVersion = obj.optInt("version", 1).coerceAtLeast(1)
    val rawType =
      typeFromGroup?.trim()?.ifBlank { null }
        ?: obj.optString("questionType", "").trim().ifBlank { null }
    val questionType = safeTruncateForEmoji(rawType ?: prompt, 80)

    val embeddedId =
      obj.optString("id", "").ifBlank { obj.optString("questionId", "") }.trim()
    val resolvedId =
      when {
        !newId.isNullOrBlank() -> newId
        (preserveEmbeddedId || isSyncedOfficial) && embeddedId.isNotBlank() -> embeddedId
        else -> "q_${System.currentTimeMillis()}_$fallbackSeq"
      }

    return CustomQuestion(
      id = resolvedId,
      prompt = prompt,
      clueItems = clueItems,
      correctAnswer = correctAnswer,
      wrongAnswers = wrongAnswers,
      levels = levels,
      topics = parsedTopics,
      customLevelIds = customLevelIds,
      isSentence = isSentence,
      questionType = questionType,
      version = qVersion,
      isCustom = !isSyncedOfficial,
      isSyncedOfficial = isSyncedOfficial,
    )
  }

  fun decodeQuestionsFromJson(
    rawJson: String,
    newId: String? = null,
    isSyncedOfficial: Boolean = false,
    preserveEmbeddedId: Boolean = false,
  ): List<CustomQuestion> {
    val trimmed = rawJson.trimStart()
    if (!trimmed.startsWith("{")) return emptyList()
    return try {
      val root = JSONObject(trimmed)
      val fmt = root.optString("format", "")
      if (fmt.isNotEmpty() && fmt != FORMAT_MARKER && fmt != LEGACY_FORMAT_MARKER) {
        return emptyList()
      }

      val questionsDict = root.optJSONObject("questions")
      if (questionsDict != null) {
        val rawEntries = mutableListOf<Pair<String, JSONObject>>()
        val keys = questionsDict.keys()
        while (keys.hasNext()) {
          val typeKey = keys.next()
          val arr = questionsDict.optJSONArray(typeKey) ?: continue
          for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            rawEntries.add(typeKey to item)
          }
        }
        val useOverrideId = if (rawEntries.size == 1) newId else null
        return rawEntries.mapIndexedNotNull { idx, (typeKey, item) ->
          decodeSingleQuestionObject(
            obj = item,
            typeFromGroup = typeKey,
            newId = useOverrideId,
            isSyncedOfficial = isSyncedOfficial,
            preserveEmbeddedId = preserveEmbeddedId,
            fallbackSeq = idx,
          )
        }
      }

      listOfNotNull(
        decodeSingleQuestionObject(
          obj = root,
          typeFromGroup = null,
          newId = newId,
          isSyncedOfficial = isSyncedOfficial,
          preserveEmbeddedId = preserveEmbeddedId,
          fallbackSeq = 0,
        )
      )
    } catch (_: Throwable) {
      emptyList()
    }
  }

  fun decodeQuestionFromJson(
    rawJson: String,
    newId: String? = null,
    isSyncedOfficial: Boolean = false,
    preserveEmbeddedId: Boolean = false,
  ): CustomQuestion? =
    decodeQuestionsFromJson(
      rawJson = rawJson,
      newId = newId,
      isSyncedOfficial = isSyncedOfficial,
      preserveEmbeddedId = preserveEmbeddedId,
    ).firstOrNull()
}
