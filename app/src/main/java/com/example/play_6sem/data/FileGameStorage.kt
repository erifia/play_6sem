package com.example.play_6sem.data

import android.content.Context
import com.example.play_6sem.model.AppRating
import com.example.play_6sem.model.GameModule
import com.example.play_6sem.model.ModuleRating
import com.example.play_6sem.model.PlayerProgress
import org.json.JSONObject

class FileGameStorage(private val context: Context) {
    private val ratingsFile = "ratings.json"
    private val progressFile = "progress.json"

    fun readRating(): AppRating {
        val text = readText(ratingsFile)
        if (text.isNullOrBlank()) {
            return defaultRating()
        }
        return try {
            val json = JSONObject(text)
            val word = json.optInt("word", 0)
            val math = json.optInt("math", 0)
            val detective = json.optInt("detective", 0)
            val daily = json.optInt("daily", 0)
            val total = word + math + detective + daily
            AppRating(
                moduleRatings = listOf(
                    ModuleRating(GameModule.WORD, word),
                    ModuleRating(GameModule.MATH, math),
                    ModuleRating(GameModule.DETECTIVE, detective),
                    ModuleRating(GameModule.DAILY, daily)
                ),
                totalPoints = total
            )
        } catch (_: Exception) {
            defaultRating()
        }
    }

    fun addPoints(module: GameModule, points: Int) {
        val current = readRating()
        val map = current.moduleRatings.associate { it.module to it.points }.toMutableMap()
        map[module] = (map[module] ?: 0) + points
        val json = JSONObject().apply {
            put("word", map[GameModule.WORD] ?: 0)
            put("math", map[GameModule.MATH] ?: 0)
            put("detective", map[GameModule.DETECTIVE] ?: 0)
            put("daily", map[GameModule.DAILY] ?: 0)
        }
        writeText(ratingsFile, json.toString())
    }

    fun readProgress(): PlayerProgress {
        val text = readText(progressFile)
        if (text.isNullOrBlank()) {
            return PlayerProgress()
        }
        return try {
            val json = JSONObject(text)
            PlayerProgress(
                wordLevel = json.optInt("wordLevel", 1),
                mathLevel = json.optInt("mathLevel", 1),
                detectiveCase = json.optInt("detectiveCase", 1),
                bonusSeconds = json.optInt("bonusSeconds", 0)
            )
        } catch (_: Exception) {
            PlayerProgress()
        }
    }

    fun writeProgress(progress: PlayerProgress) {
        val json = JSONObject().apply {
            put("wordLevel", progress.wordLevel)
            put("mathLevel", progress.mathLevel)
            put("detectiveCase", progress.detectiveCase)
            put("bonusSeconds", progress.bonusSeconds)
        }
        writeText(progressFile, json.toString())
    }

    private fun defaultRating(): AppRating {
        return AppRating(
            moduleRatings = listOf(
                ModuleRating(GameModule.WORD, 0),
                ModuleRating(GameModule.MATH, 0),
                ModuleRating(GameModule.DETECTIVE, 0),
                ModuleRating(GameModule.DAILY, 0)
            ),
            totalPoints = 0
        )
    }

    private fun readText(name: String): String? {
        return runCatching {
            context.openFileInput(name).bufferedReader().use { it.readText() }
        }.getOrNull()
    }

    private fun writeText(name: String, content: String) {
        context.openFileOutput(name, Context.MODE_PRIVATE).bufferedWriter().use { writer ->
            writer.write(content)
        }
    }
}
