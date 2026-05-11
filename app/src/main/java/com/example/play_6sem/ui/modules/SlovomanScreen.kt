package com.example.play_6sem.ui.modules

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.play_6sem.data.GameContent
import com.example.play_6sem.model.PlayerProgress
import com.example.play_6sem.ui.GlassCard
import com.example.play_6sem.ui.GradientBackground
import kotlinx.coroutines.delay

@Composable
fun SlovomanScreen(
    progress: PlayerProgress,
    onBack: () -> Unit,
    onCompleted: (points: Int, nextLevel: Int) -> Unit
) {
    val level = GameContent.wordLevels[(progress.wordLevel - 1).coerceIn(0, GameContent.wordLevels.lastIndex)]
    var current by remember(level.id) { mutableStateOf("") }
    val found = remember(level.id) { mutableStateListOf<String>() }
    var score by remember(level.id) { mutableIntStateOf(if (level.penalizeRepeat) 50 else 0) }
    var paused by remember(level.id) { mutableStateOf(false) }
    var secLeft by remember(level.id) { mutableIntStateOf(level.timeLimitSec ?: 0) }
    var message by remember(level.id) { mutableStateOf("Соберите слова из букв") }
    var isSuccessState by remember(level.id) { mutableStateOf<Boolean?>(null) }
    var awarded by remember(level.id) { mutableStateOf(false) }
    var hintsLeft by remember(level.id) { mutableIntStateOf(2) }

    LaunchedEffect(level.id, paused) {
        while (!paused && level.timeLimitSec != null && secLeft > 0) {
            delay(1000)
            secLeft--
        }
        if (level.timeLimitSec != null && secLeft == 0) {
            message = "Время вышло"
        }
    }

    fun submitWord() {
        if (current.isBlank()) return
        val normalizedInput = if (level.reverseInput) current.reversed() else current
        val upper = normalizedInput.uppercase()
        val valid = level.words.any { it.uppercase() == upper } &&
            upper.length >= level.minLength &&
            (level.requiredLetter == null || upper.contains(level.requiredLetter, ignoreCase = true))

        when {
            found.contains(upper) && level.penalizeRepeat -> {
                score -= 10
                message = "Повтор! -10"
                isSuccessState = false
            }
            valid && !found.contains(upper) -> {
                found.add(upper)
                score += level.scorePerWord
                message = "Найдено: $upper"
                isSuccessState = true
            }
            else -> {
                message = "Не подходит"
                isSuccessState = false
            }
        }
        current = ""

        val passed = found.size >= level.targetCount
        if (passed && !awarded) {
            val finalScore = score + level.completionBonus
            onCompleted(finalScore, level.id + 1)
            message = "Уровень пройден: +$finalScore"
            isSuccessState = true
            awarded = true
        }
        if (level.penalizeRepeat && score <= 0) {
            message = "Баланс очков закончился. Попробуйте снова."
            isSuccessState = false
        }
    }

    fun useHint() {
        if (hintsLeft <= 0) {
            message = "Подсказки закончились"
            isSuccessState = false
            return
        }
        val remaining = level.words.firstOrNull { !found.contains(it.uppercase()) }
        if (remaining == null) {
            message = "Все слова уже найдены"
            return
        }
        val clue = when {
            remaining.length <= 2 -> "Слово начинается на '${remaining.first()}'"
            else -> "Подсказка: ${remaining.first()}...${remaining.last()} (${remaining.length} букв)"
        }
        hintsLeft--
        message = clue
        isSuccessState = null
    }

    GradientBackground {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                LevelTopBar(
                    title = "Словоман: уровень ${level.id}",
                    timerText = level.timeLimitSec?.let { "Таймер: $secLeft сек" },
                    onPause = { paused = true },
                    onReset = {
                        current = ""
                        found.clear()
                        score = if (level.penalizeRepeat) 50 else 0
                        secLeft = level.timeLimitSec ?: 0
                        message = "Уровень сброшен"
                    }
                )
            }
            if (paused) {
                item {
                    PauseMenu(onContinue = { paused = false }, onReset = {
                        current = ""
                        found.clear()
                        score = if (level.penalizeRepeat) 50 else 0
                        secLeft = level.timeLimitSec ?: 0
                        paused = false
                    }, onExit = onBack)
                }
            }
            item {
                GlassCard {
                    Text("Основа: ${level.mainWord}", style = MaterialTheme.typography.headlineSmall)
                    Text("Найдено ${found.size}/${level.targetCount} | Очки: $score")
                    Text("Подсказки: $hintsLeft")
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Text(
                            text = message,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    when (isSuccessState) {
                                        true -> Color(0xFFD6F5E4)
                                        false -> Color(0xFFFFE0E0)
                                        null -> Color(0xFFEAF6FF)
                                    }
                                )
                                .padding(8.dp)
                        )
                    }
                    if (level.requiredLetter != null) Text("Условие: слово должно содержать букву '${level.requiredLetter}'")
                    if (level.minLength > 0) Text("Условие: длина >= ${level.minLength}")
                    if (level.reverseInput) Text("Условие: вводите слово задом-наперед")
                }
            }
            item {
                GlassCard {
                    val letters = level.mainWord.toCharArray().map { it.toString() }
                    letters.chunked(5).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 3.dp)) {
                            row.forEach { ch ->
                                OutlinedButton(onClick = { current += ch }) { ButtonLabel(ch) }
                            }
                        }
                    }
                    Text("Сборка: $current", modifier = Modifier.padding(top = 10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { if (current.isNotEmpty()) current = current.dropLast(1) },
                                modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                            ) { ButtonLabel("Стереть") }
                            Button(
                                onClick = { submitWord() },
                                modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                            ) { ButtonLabel("Подтвердить") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { useHint() },
                                modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                            ) { ButtonLabel("Подсказка") }
                            OutlinedButton(
                                onClick = onBack,
                                modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                            ) { ButtonLabel("В меню") }
                        }
                    }
                }
            }
            item {
                GlassCard {
                    Text("Найденные слова:")
                    Text(found.joinToString(", ").ifBlank { "Пока пусто" }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}
