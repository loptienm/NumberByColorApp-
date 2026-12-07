package com.example.model

import com.example.engine.ChallengeQuestion

enum class PracticeTopic(val key: String, val label: String, val description: String) {
  EARLY_SPELLING("early_spelling", "Early Spelling (3-letter)", "3-letter words & A–Z letter order"),
  MORE_SPELLING("more_spelling", "Spelling (4–5 letters)", "Longer words & 2-letter phonics"),
  COUNTING("counting", "Counting & Numbers", "Counting objects, missing numbers & skip counting"),
  PATTERNS("patterns", "Patterns & Shapes", "Visual AB, AAB, ABB & shape patterns"),
  EARLY_MATH("early_math", "Simple Math (+ / −)", "Emoji addition & early subtraction"),
  OLDER_MATH("older_math", "Older Kids Math (× / ÷)", "2-digit math, × / ÷, fractions & word problems"),
  SPANISH_BASICS("spanish_basics", "Targeted Spanish (Basics)", "Spanish words, numbers, colors & easy phrases"),
  SPANISH_INTERMEDIATE("spanish_more", "Targeted Spanish (More)", "Spanish sentences & fill-in-the-blank practice"),
  ;

  companion object {
    fun fromKey(key: String): PracticeTopic? = entries.firstOrNull { it.key == key }
  }
}

fun ChallengeMode.includedPracticeTopics(): Set<PracticeTopic> =
  when (this) {
    ChallengeMode.PRE_K ->
      setOf(
        PracticeTopic.COUNTING,
        PracticeTopic.PATTERNS,
        PracticeTopic.EARLY_SPELLING,
        PracticeTopic.MORE_SPELLING,
        PracticeTopic.EARLY_MATH,
      )
    ChallengeMode.KINDER ->
      setOf(
        PracticeTopic.COUNTING,
        PracticeTopic.PATTERNS,
        PracticeTopic.EARLY_SPELLING,
        PracticeTopic.MORE_SPELLING,
        PracticeTopic.EARLY_MATH,
        PracticeTopic.SPANISH_BASICS,
      )
    ChallengeMode.OLDER ->
      setOf(
        PracticeTopic.OLDER_MATH,
        PracticeTopic.SPANISH_BASICS,
        PracticeTopic.SPANISH_INTERMEDIATE,
      )
    ChallengeMode.OFF -> emptySet()
  }

enum class QuestionTypePreset(
  val key: String,
  val label: String,
  val defaultPrompt: String,
  val clueHint: String,
  val defaultIsSentence: Boolean = false,
) {
  FIND_MISSING_LETTER(
    key = "missing_letter",
    label = "Find the missing letter!",
    defaultPrompt = "Find the missing letter!",
    clueHint = "e.g. 🐸, F, ?, ?, G",
  ),
  FIND_MISSING_NUMBER(
    key = "missing_number",
    label = "Find the missing number!",
    defaultPrompt = "Find the missing number!",
    clueHint = "e.g. 4, ?, 6, 7",
  ),
  WHAT_COMES_NEXT(
    key = "what_comes_next",
    label = "What comes next?",
    defaultPrompt = "What comes next?",
    clueHint = "e.g. 🔴, 🔵, 🔴, ?",
  ),
  TRANSLATE_TO_SPANISH(
    key = "translate_to_spanish",
    label = "Translate to Spanish!",
    defaultPrompt = "How do you say this in Spanish?",
    clueHint = "e.g. 🐶  or  dog",
  ),
  TRANSLATE_TO_ENGLISH(
    key = "translate_to_english",
    label = "Translate to English!",
    defaultPrompt = "What does this mean in English?",
    clueHint = "e.g. perro  or  El gato es grande.",
  ),
  SOLVE_MATH(
    key = "solve_math",
    label = "Solve the math problem!",
    defaultPrompt = "Solve the math problem!",
    clueHint = "e.g. 6, ×, 7, =, ?",
  ),
  ;

  companion object {
    fun fromLabelOrPrompt(raw: String): QuestionTypePreset? {
      val clean = raw.trim()
      if (clean.isEmpty()) return null
      return entries.firstOrNull {
        it.label.equals(clean, ignoreCase = true) ||
          it.defaultPrompt.equals(clean, ignoreCase = true) ||
          it.key.equals(clean, ignoreCase = true)
      }
    }
  }
}

fun safeTruncateForEmoji(value: String, maxChars: Int): String {
  if (value.length <= maxChars) return value
  if (maxChars <= 0) return ""
  var end = maxChars
  if (value[end - 1].isHighSurrogate()) {
    end--
  }
  while (end > 0 && (value[end - 1] == '\u200D' || value[end - 1] == '\uFE0F')) {
    if (end >= 2 && value[end - 2].isLowSurrogate() && end >= 3 && value[end - 3].isHighSurrogate()) {
      break
    }
    end--
  }
  return value.substring(0, end.coerceAtLeast(0))
}

data class CustomEducationLevel(
  val id: String,
  val name: String,
  val description: String = "",
  val topics: Set<PracticeTopic> = emptySet(),
  val version: Int = 1,
  val isCustom: Boolean = true,
  val isSyncedOfficial: Boolean = false,
)

data class CustomQuestion(
  val id: String,
  val prompt: String,
  val clueItems: List<String> = emptyList(),
  val correctAnswer: String,
  val wrongAnswers: List<String>,
  val levels: Set<ChallengeMode> = setOf(ChallengeMode.PRE_K),
  val topics: Set<PracticeTopic> = emptySet(),
  val customLevelIds: Set<String> = emptySet(),
  val isSentence: Boolean = false,
  val questionType: String = "",
  val version: Int = 1,
  val isCustom: Boolean = true,
  val isSyncedOfficial: Boolean = false,
) {
  fun effectiveQuestionType(): String =
    questionType.trim().ifBlank {
      QuestionTypePreset.fromLabelOrPrompt(prompt)?.label ?: prompt.trim().ifBlank { "Custom" }
    }

  fun toChallengeQuestion(): ChallengeQuestion {
    val cleanCorrect = correctAnswer.trim()
    val cleanWrong =
      wrongAnswers
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.equals(cleanCorrect, ignoreCase = false) }
        .distinct()
        .take(3)
    val resolvedItems: List<String?> =
      clueItems
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .map { token -> if (token == "?" || token == "_") null else token }

    return ChallengeQuestion(
      title = prompt.trim(),
      items = resolvedItems,
      correct = cleanCorrect,
      options = (listOf(cleanCorrect) + cleanWrong).shuffled(),
      isSentence = isSentence,
    )
  }

  companion object {
    fun parseClueTokens(rawInput: String, isSentence: Boolean): List<String> {
      val trimmed = rawInput.trim()
      if (trimmed.isEmpty()) return emptyList()
      if (isSentence) return listOf(trimmed)
      val tokens =
        if (trimmed.contains(',')) {
          trimmed.split(',').map { it.trim() }.filter { it.isNotEmpty() }
        } else {
          trimmed.split(Regex("\\s+")).map { it.trim() }.filter { it.isNotEmpty() }
        }
      return tokens
    }

    fun formatClueTokens(clueItems: List<String>, isSentence: Boolean): String {
      if (clueItems.isEmpty()) return ""
      return if (isSentence) clueItems.joinToString(" ") else clueItems.joinToString(", ")
    }
  }
}
