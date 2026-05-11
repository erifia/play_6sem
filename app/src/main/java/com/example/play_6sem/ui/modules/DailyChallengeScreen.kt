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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.play_6sem.model.PlayerProgress
import com.example.play_6sem.ui.GlassCard
import com.example.play_6sem.ui.GradientBackground
import java.time.LocalDate

@Composable
fun DailyChallengeScreen(
    progress: PlayerProgress,
    onBack: () -> Unit,
    onAward: (points: Int, bonusSec: Int) -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val daySeed = remember { LocalDate.now().dayOfYear }
    val type = remember(daySeed) { if (daySeed % 2 == 0) "math" else "word" }
    var answer by remember { mutableStateOf("") }
    var tries by remember { mutableIntStateOf(0) }
    var done by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf("Сегодняшний вызов уже готов") }
    var paused by remember { mutableStateOf(false) }
    var successState by remember { mutableStateOf<Boolean?>(null) }
    var hintsLeft by remember { mutableIntStateOf(2) }
    val feedbackBg by animateColorAsState(
        targetValue = when (successState) {
            true -> Color(0xFFD6F5E4)
            false -> Color(0xFFFFE0E0)
            null -> Color(0xFFEAF6FF)
        },
        label = "daily_feedback"
    )

    GradientBackground {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                LevelTopBar(
                    title = "Daily Challenge",
                    timerText = "Тип: ${if (type == "math") "Математика" else "Слово"}",
                    onPause = { paused = true },
                    onReset = {
                        answer = ""
                        tries = 0
                        done = false
                        text = "Вызов сброшен"
                    }
                )
            }
            if (paused) {
                item {
                    PauseMenu(
                        onContinue = { paused = false },
                        onReset = {
                            answer = ""
                            tries = 0
                            done = false
                            paused = false
                        },
                        onExit = onBack
                    )
                }
            }
            item {
                GlassCard {
                    Text("Правило и бонус", style = MaterialTheme.typography.titleLarge)
                    if (type == "math") {
                        Text("Решите: 27 + 15 = ?")
                        Text("Награда: +25 к рейтингу Daily и +3 сек к таймеру математики")
                    } else {
                        Text("Соберите слово из букв Л И С А: ответ из 4 букв")
                        Text("Награда: +20 к рейтингу Daily и +2 сек к таймеру математики")
                    }
                    Text("Ваш бонус таймера сейчас: +${progress.bonusSeconds} сек")
                    OutlinedButton(
                        onClick = {
                            if (hintsLeft <= 0) {
                                text = "Подсказки закончились"
                                successState = false
                            } else {
                                hintsLeft--
                                text = if (type == "math") {
                                    "Подсказка: сумма больше 40 и меньше 45"
                                } else {
                                    "Подсказка: слово начинается на 'М' и заканчивается на 'Е'"
                                }
                                successState = null
                            }
                        },
                        modifier = Modifier.padding(top = 6.dp)
                    ) { ButtonLabel("Подсказка ($hintsLeft)") }
                }
            }
            item {
                GlassCard {
                    OutlinedTextField(
                        value = answer,
                        onValueChange = {
                            answer = if (type == "math") {
                                it.filter(Char::isDigit).take(8)
                            } else {
                                it.uppercase().take(6)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(if (type == "math") "Введите число" else "Введите слово") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (type == "math") KeyboardType.Number else KeyboardType.Text,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = {
                            tries++
                            val ok = if (type == "math") {
                                answer.toIntOrNull() == 42
                            } else {
                                answer.equals("СИЛА", ignoreCase = true)
                            }
                            if (ok && !done) {
                                done = true
                                val points = if (type == "math") 25 else 20
                                val bonus = if (type == "math") 3 else 2
                                onAward(points, bonus)
                                text = "Успех! +$points очков, бонус +$bonus сек"
                                successState = true
                            } else if (!ok) {
                                text = "Пока неверно. Попытка $tries"
                                successState = false
                            }
                            keyboardController?.hide()
                        })
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(onClick = { answer = "" }, modifier = Modifier.weight(1f)) { ButtonLabel("Очистить") }
                        Button(onClick = {
                            tries++
                            val ok = if (type == "math") {
                                answer.toIntOrNull() == 42
                            } else {
                                answer.equals("СИЛА", ignoreCase = true)
                            }
                            if (ok && !done) {
                                done = true
                                val points = if (type == "math") 25 else 20
                                val bonus = if (type == "math") 3 else 2
                                onAward(points, bonus)
                                text = "Успех! +$points очков, бонус +$bonus сек"
                                successState = true
                            } else if (!ok) {
                                text = "Пока неверно. Попытка $tries"
                                successState = false
                            }
                            keyboardController?.hide()
                        }, modifier = Modifier.weight(1f)) { ButtonLabel("Проверить") }
                    }
                    Text(
                        text,
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .fillMaxWidth()
                            .background(feedbackBg)
                            .padding(8.dp)
                    )
                    OutlinedButton(onClick = onBack, modifier = Modifier.padding(top = 8.dp)) { ButtonLabel("В меню") }
                }
            }
        }
    }
}
