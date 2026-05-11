package com.example.play_6sem.data

import com.example.play_6sem.model.DetectiveCase
import com.example.play_6sem.model.MathLevelConfig
import com.example.play_6sem.model.MathTask
import com.example.play_6sem.model.WordLevelConfig
import kotlin.random.Random

object GameContent {
    val wordLevels = listOf(
        WordLevelConfig(
            id = 1,
            mainWord = "СТОЛ",
            words = listOf("ЛОТОС", "ЛОТО", "СТО", "СОТ"),
            targetCount = 3,
            timeLimitSec = null,
            scorePerWord = 2,
            completionBonus = 10
        ),
        WordLevelConfig(
            id = 2,
            mainWord = "ПАРКЕТ",
            words = listOf("ПАРК", "КАРТА", "РЕКА", "ПАРА", "ПАКЕТ"),
            targetCount = 3,
            timeLimitSec = 90,
            scorePerWord = 2,
            completionBonus = 0
        ),
        WordLevelConfig(
            id = 3,
            mainWord = "ЗАМОРОЗКА",
            words = listOf("ЗАМОК", "МОРОЗ", "РОЗА", "КОЗА", "РОМА"),
            targetCount = 5,
            timeLimitSec = 90,
            scorePerWord = 3,
            completionBonus = 20
        ),
        WordLevelConfig(
            id = 4,
            mainWord = "ТРАНСПОРТ",
            words = listOf("ТРАНС", "ПОРТ", "РОСТ", "СОРТ", "СТАРТ", "ТОРТ"),
            targetCount = 6,
            timeLimitSec = null,
            scorePerWord = 3,
            completionBonus = 20,
            minLength = 4
        ),
        WordLevelConfig(
            id = 5,
            mainWord = "КОМПОЗИТОР",
            words = listOf("КОТ", "РОТ", "МИР", "ПОРТ", "ТОП", "КОМПОТ"),
            targetCount = 4,
            timeLimitSec = null,
            scorePerWord = 4,
            completionBonus = 25,
            requiredLetter = 'О'
        ),
        WordLevelConfig(
            id = 6,
            mainWord = "ПЛАНЕТАРИЙ",
            words = listOf("ПЛАН", "ЛИРА", "ПАРИ", "ТИР", "РАНЕТ"),
            targetCount = 5,
            timeLimitSec = null,
            scorePerWord = 5,
            completionBonus = 0,
            penalizeRepeat = true
        ),
        WordLevelConfig(
            id = 7,
            mainWord = "КРОВАТЬ",
            words = listOf("КРОВ", "КОТ", "КРОТ", "РОК", "КРОВЬ"),
            targetCount = 5,
            timeLimitSec = null,
            scorePerWord = 6,
            completionBonus = 30,
            requiredLetter = 'К'
        ),
        WordLevelConfig(
            id = 8,
            mainWord = "ВОДОПАД",
            words = listOf("ВОДА", "ПАД", "ДОВОД"),
            targetCount = 2,
            timeLimitSec = null,
            scorePerWord = 8,
            completionBonus = 40,
            reverseInput = true
        )
    )

    fun generateMathLevel(level: Int): MathLevelConfig {
        return when (level) {
            1 -> MathLevelConfig(
                id = 1,
                title = "Верный выбор",
                tasks = (1..5).map {
                    val a = Random.nextInt(1, 10)
                    val b = Random.nextInt(1, 10)
                    if (Random.nextBoolean()) MathTask("$a + $b", a + b) else MathTask("$a - $b", a - b)
                },
                perTaskTimeSec = 10,
                lives = 2,
                manualInput = false,
                requiredCorrect = 4,
                scoreOnPass = 40
            )

            2 -> MathLevelConfig(
                id = 2,
                title = "Быстрый спринт",
                tasks = (1..5).map {
                    val a = Random.nextInt(2, 15)
                    val b = Random.nextInt(2, 15)
                    MathTask("$a + $b", a + b)
                },
                perTaskTimeSec = 7,
                lives = 2,
                manualInput = false,
                requiredCorrect = 4,
                scoreOnPass = 50
            )

            3 -> MathLevelConfig(
                id = 3,
                title = "Ручной ввод",
                tasks = (1..6).map {
                    val a = Random.nextInt(10, 40)
                    val b = Random.nextInt(5, 20)
                    MathTask("$a + $b", a + b)
                },
                perTaskTimeSec = 7,
                lives = 2,
                manualInput = true,
                requiredCorrect = 5,
                scoreOnPass = 150
            )

            4 -> MathLevelConfig(
                id = 4,
                title = "Два действия",
                tasks = (1..5).map {
                    val a = Random.nextInt(4, 15)
                    val b = Random.nextInt(2, 8)
                    val c = Random.nextInt(2, 6)
                    MathTask("$a + $b × $c", a + b * c)
                },
                perTaskTimeSec = 10,
                lives = 2,
                manualInput = true,
                requiredCorrect = 4,
                scoreOnPass = 170
            )

            else -> MathLevelConfig(
                id = 5,
                title = "Смешанный марафон",
                tasks = (1..7).map {
                    val a = Random.nextInt(20, 150)
                    val b = Random.nextInt(10, 80)
                    if (Random.nextBoolean()) MathTask("$a + $b", a + b) else MathTask("$a - $b", a - b)
                },
                perTaskTimeSec = 12,
                lives = 2,
                manualInput = true,
                requiredCorrect = 6,
                scoreOnPass = 220
            )
        }
    }

    val detectiveCases = listOf(
        DetectiveCase(
            id = 1,
            title = "Пропавшее яблоко",
            story = "Школа. У учителя исчезло яблоко. Лена говорит, что видела Диму у класса. Дима зашёл за телефоном. Коля говорит, что не был в классе, но упомянул, что яблоко было вкусным.",
            options = listOf("Лена", "Дима", "Коля"),
            correctIndex = 2,
            explanation = "Коля противоречит сам себе: не был в классе, но знает детали про яблоко.",
            scoreOnPass = 40
        ),
        DetectiveCase(
            id = 2,
            title = "Муха в кофе",
            story = "Посетитель попросил новую чашку кофе после мухи. Попробовав новую, понял, что это та же чашка.",
            options = listOf("По температуре", "Кофе уже был сладким", "По цвету чашки"),
            correctIndex = 1,
            explanation = "Он уже положил сахар в первую чашку, а во второй кофе тоже оказался сладким.",
            scoreOnPass = 50
        ),
        DetectiveCase(
            id = 3,
            title = "Семь колокольчиков",
            story = "У магазина с названием 'Семь колокольчиков' висит 8 колокольчиков. Владелец не исправляет это.",
            options = listOf("Не замечает", "Это маркетинговый трюк", "Так требуют правила улицы"),
            correctIndex = 1,
            explanation = "Несоответствие привлекает внимание людей и повышает продажи.",
            scoreOnPass = 60
        ),
        DetectiveCase(
            id = 4,
            title = "Сон сторожа",
            story = "Сторож сообщил о бомбе, найденной на складе. Трагедию предотвратили, но начальник его уволил.",
            options = listOf("Несправедливо", "Справедливо: сторож спал", "Справедливо: он опоздал"),
            correctIndex = 1,
            explanation = "Сторож работал в ночную смену и не должен был спать.",
            scoreOnPass = 70
        )
    )
}
