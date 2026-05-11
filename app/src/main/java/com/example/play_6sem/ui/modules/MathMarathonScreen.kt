package com.example.play_6sem.ui.modules

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import com.example.play_6sem.data.GameContent
import com.example.play_6sem.model.PlayerProgress
import com.example.play_6sem.ui.GlassCard
import com.example.play_6sem.ui.GradientBackground
import kotlin.random.Random
import kotlinx.coroutines.delay

@Composable
fun MathMarathonScreen(
    progress: PlayerProgress,
    onBack: () -> Unit,
    onCompleted: (points: Int, nextLevel: Int, bonusSec: Int) -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val levelIndex = (progress.mathLevel - 1).coerceAtLeast(0)
    val level = remember(levelIndex) { GameContent.generateMathLevel(levelIndex + 1) }
    var idx by remember(level.id) { mutableIntStateOf(0) }
    var correct by remember(level.id) { mutableIntStateOf(0) }
    var errors by remember(level.id) { mutableIntStateOf(0) }
    var score by remember(level.id) { mutableIntStateOf(0) }
    var paused by remember(level.id) { mutableStateOf(false) }
    var timeLeft by remember(level.id) { mutableIntStateOf(level.perTaskTimeSec + progress.bonusSeconds) }
    var input by remember(level.id) { mutableStateOf("") }
    var result by remember(level.id) { mutableStateOf("") }
    var awarded by remember(level.id) { mutableStateOf(false) }
    var isCorrectState by remember(level.id) { mutableStateOf<Boolean?>(null) }
    var hintsLeft by remember(level.id) { mutableIntStateOf(2) }
    val hiddenOptions = remember(level.id) { mutableStateListOf<Int>() }
    val feedbackBg by animateColorAsState(
        targetValue = when (isCorrectState) {
            true -> Color(0xFFD6F5E4)
            false -> Color(0xFFFFE0E0)
            null -> Color(0xFFEAF6FF)
        },
        label = "math_feedback"
    )

    val task = level.tasks.getOrNull(idx)
    val finished = task == null || errors >= level.lives
    val optionList = if (!level.manualInput && task != null) {
        remember(task.expression) {
            (listOf(task.answer) + List(3) { task.answer + Random.nextInt(-9, 10) })
                .distinct()
                .shuffled()
                .take(4)
        }
    } else {
        emptyList()
    }

    LaunchedEffect(idx, paused) {
        hiddenOptions.clear()
        timeLeft = level.perTaskTimeSec + progress.bonusSeconds
        while (!paused && timeLeft > 0 && !finished) {
            delay(1000)
            timeLeft--
        }
        if (timeLeft == 0 && !finished) {
            errors++
            idx++
        }
    }

    fun handleAnswer(answer: Int) {
        val currentTask = task ?: return
        if (answer == currentTask.answer) {
            correct++
            score += 20 + timeLeft
            isCorrectState = true
        } else {
            errors++
            score -= 10
            isCorrectState = false
        }
        idx++
        input = ""
    }

    fun useHint() {
        val currentTask = task ?: return
        if (hintsLeft <= 0) {
            result = "Подсказки закончились"
            return
        }
        hintsLeft--
        if (!level.manualInput) {
            val wrong = optionList.filter { it != currentTask.answer && !hiddenOptions.contains(it) }.take(2)
            hiddenOptions.addAll(wrong)
            result = "Подсказка: убраны 1-2 неверных варианта"
        } else {
            val parity = if (currentTask.answer % 2 == 0) "четное" else "нечетное"
            result = "Подсказка: ответ $parity число"
        }
    }

    GradientBackground {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                LevelTopBar(
                    title = "Math: ${level.title}",
                    timerText = "Время: $timeLeft | Ошибки: $errors/${level.lives}",
                    onPause = { paused = true },
                    onReset = {
                        idx = 0
                        correct = 0
                        errors = 0
                        score = 0
                        input = ""
                        result = "Уровень сброшен"
                    }
                )
            }
            if (paused) {
                item {
                    PauseMenu(onContinue = { paused = false }, onReset = {
                        idx = 0
                        correct = 0
                        errors = 0
                        score = 0
                        input = ""
                        paused = false
                    }, onExit = onBack)
                }
            }
            if (!finished) {
                item {
                    GlassCard {
                        Text("Задание ${idx + 1}/${level.tasks.size}", style = MaterialTheme.typography.titleMedium)
                        Text("${task?.expression ?: "..."} = ?", style = MaterialTheme.typography.headlineSmall)
                        Text("Очки: $score | Верно: $correct | Подсказки: $hintsLeft")
                        OutlinedButton(onClick = { useHint() }, modifier = Modifier.padding(top = 4.dp)) { ButtonLabel("Подсказка") }
                    }
                }
                if (!level.manualInput) {
                    item {
                        GlassCard {
                            optionList.forEach { option ->
                                if (!hiddenOptions.contains(option)) {
                                    Button(onClick = { handleAnswer(option) }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                        ButtonLabel(option.toString())
                                    }
                                }
                            }
                        }
                    }
                } else {
                    item {
                        GlassCard {
                            OutlinedTextField(
                                value = input,
                                onValueChange = { input = it.filter(Char::isDigit).take(8) },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Введите ответ") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = {
                                    handleAnswer(input.toIntOrNull() ?: Int.MIN_VALUE)
                                    keyboardController?.hide()
                                })
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { input = "" },
                                    modifier = Modifier.weight(1f)
                                ) { ButtonLabel("Очистить") }
                                Button(
                                    onClick = {
                                        handleAnswer(input.toIntOrNull() ?: Int.MIN_VALUE)
                                        keyboardController?.hide()
                                    },
                                    modifier = Modifier.weight(1f)
                                ) { ButtonLabel("Проверить") }
                            }
                        }
                    }
                }
            } else {
                item {
                    val passed = correct >= level.requiredCorrect && errors < level.lives
                    if (passed) {
                        val reward = level.scoreOnPass + score.coerceAtLeast(0)
                        val bonusTimer = if (level.id % 2 == 0) 2 else 1
                        if (!awarded) {
                            onCompleted(reward, level.id + 1, bonusTimer)
                            awarded = true
                            result = "Победа: +$reward очков, бонус таймера +$bonusTimer сек"
                        }
                    } else if (result.isBlank()) {
                        result = "Уровень не пройден. Попробуйте ещё раз."
                    }
                    GlassCard {
                        Text(result, style = MaterialTheme.typography.titleMedium)
                        Text("Верно: $correct из ${level.tasks.size}, ошибок: $errors")
                        Text(
                            if (isCorrectState == true) "Последний ответ: верный" else if (isCorrectState == false) "Последний ответ: неверный" else "Решайте задания",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .background(feedbackBg)
                                .padding(8.dp)
                        )
                        OutlinedButton(onClick = onBack, modifier = Modifier.padding(top = 6.dp)) { ButtonLabel("В меню") }
                    }
                }
            }
        }
    }
}
