package com.example.play_6sem.ui.modules

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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

@Composable
fun DetectiveScreen(
    progress: PlayerProgress,
    onBack: () -> Unit,
    onCompleted: (points: Int, nextCase: Int) -> Unit
) {
    var currentCaseId by remember { mutableIntStateOf(progress.detectiveCase.coerceIn(1, GameContent.detectiveCases.size)) }
    val caseIndex = (currentCaseId - 1).coerceIn(0, GameContent.detectiveCases.lastIndex)
    val detectiveCase = GameContent.detectiveCases[caseIndex]
    var selected by remember(detectiveCase.id) { mutableIntStateOf(-1) }
    var feedback by remember(detectiveCase.id) { mutableStateOf("Выберите правильную версию") }
    var awarded by remember(detectiveCase.id) { mutableStateOf(false) }
    var paused by remember(detectiveCase.id) { mutableStateOf(false) }
    var isCorrectState by remember(detectiveCase.id) { mutableStateOf<Boolean?>(null) }
    var hintsLeft by remember(detectiveCase.id) { mutableIntStateOf(2) }
    val feedbackBg by animateColorAsState(
        targetValue = when (isCorrectState) {
            true -> Color(0xFFD6F5E4)
            false -> Color(0xFFFFE0E0)
            null -> Color(0xFFEAF6FF)
        },
        label = "detective_feedback"
    )

    GradientBackground {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                LevelTopBar(
                    title = "Детектив: дело ${detectiveCase.id}",
                    timerText = null,
                    onPause = { paused = true },
                    onReset = {
                        selected = -1
                        feedback = "Уровень сброшен"
                        awarded = false
                    }
                )
            }
            if (paused) {
                item {
                    PauseMenu(
                        onContinue = { paused = false },
                        onReset = {
                            selected = -1
                            feedback = "Уровень сброшен"
                            awarded = false
                            paused = false
                        },
                        onExit = onBack
                    )
                }
            }
            item {
                GlassCard {
                    Text(detectiveCase.title, style = MaterialTheme.typography.headlineSmall)
                    Text(detectiveCase.story)
                }
            }
            item {
                GlassCard {
                    detectiveCase.options.forEachIndexed { index, option ->
                        Button(
                            onClick = { selected = index },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) { ButtonLabel(option) }
                    }
                    OutlinedButton(onClick = {
                        if (hintsLeft <= 0) {
                            feedback = "Подсказки закончились"
                        } else {
                            hintsLeft--
                            feedback = "Подсказка: ищите противоречие в показаниях и лишние детали."
                        }
                    }, modifier = Modifier.padding(top = 6.dp)) { ButtonLabel("Подсказка ($hintsLeft)") }
                    OutlinedButton(onClick = {
                        if (selected == detectiveCase.correctIndex) {
                            feedback = "Верно! ${detectiveCase.explanation}"
                            isCorrectState = true
                            if (!awarded) {
                                val nextId = (detectiveCase.id + 1).coerceAtMost(GameContent.detectiveCases.size)
                                onCompleted(detectiveCase.scoreOnPass, nextId)
                                awarded = true
                                if (detectiveCase.id < GameContent.detectiveCases.size) {
                                    currentCaseId = detectiveCase.id + 1
                                }
                            }
                        } else {
                            feedback = "Неверно. ${detectiveCase.explanation}"
                            isCorrectState = false
                        }
                    }, modifier = Modifier.padding(top = 6.dp)) { ButtonLabel("Проверить") }
                    Text(feedback, modifier = Modifier.padding(top = 8.dp), color = Color(0xFF1F3850))
                    Box(modifier = Modifier.fillMaxWidth().padding(top = 6.dp).background(feedbackBg).padding(8.dp)) {
                        Text(if (isCorrectState == true) "Отлично! Переход к следующему делу." else "Проверьте версии и продолжайте.")
                    }
                    OutlinedButton(onClick = onBack, modifier = Modifier.padding(top = 8.dp)) { ButtonLabel("В меню") }
                }
            }
        }
    }
}
