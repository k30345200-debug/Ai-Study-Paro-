package com.example.data.repository

import com.example.BuildConfig
import com.example.data.api.*
import com.example.data.database.PlannerTaskDao
import com.example.data.database.SavedNoteDao
import com.example.data.database.UserVaultItemDao
import com.example.data.model.PlannerTask
import com.example.data.model.SavedNote
import com.example.data.model.UserVaultItem
import kotlinx.coroutines.flow.Flow
import java.io.IOException

class StudyRepository(
    private val savedNoteDao: SavedNoteDao,
    private val plannerTaskDao: PlannerTaskDao,
    private val userVaultItemDao: UserVaultItemDao,
    private val apiService: GeminiApiService
) {
    // Local Room Database sources
    val allNotes: Flow<List<SavedNote>> = savedNoteDao.getAllNotes()
    val allTasks: Flow<List<PlannerTask>> = plannerTaskDao.getAllTasks()
    val allVaultItems: Flow<List<UserVaultItem>> = userVaultItemDao.getAllVaultItems()

    suspend fun saveNote(note: SavedNote) = savedNoteDao.insert(note)
    suspend fun deleteNote(note: SavedNote) = savedNoteDao.delete(note)
    suspend fun deleteAllNotes() = savedNoteDao.deleteAll()

    suspend fun saveTask(task: PlannerTask) = plannerTaskDao.insert(task)
    suspend fun updateTask(task: PlannerTask) = plannerTaskDao.update(task)
    suspend fun deleteTask(task: PlannerTask) = plannerTaskDao.delete(task)

    suspend fun saveVaultItem(item: UserVaultItem) = userVaultItemDao.insert(item)
    suspend fun deleteVaultItem(item: UserVaultItem) = userVaultItemDao.delete(item)
    suspend fun deleteAllVaultItems() = userVaultItemDao.deleteAll()

    // Remote Gemini API sources
    suspend fun generateNotes(prompt: String, imageB64: String?, mimeType: String?): NoteResponse {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val parts = mutableListOf<Part>()
        parts.add(Part(text = prompt))
        if (!imageB64.isNullOrEmpty() && !mimeType.isNullOrEmpty()) {
            parts.add(Part(inlineData = InlineData(mimeType = mimeType, data = imageB64)))
        }

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = parts)),
            generationConfig = GenerationConfig(
                responseMimeType = "application/json",
                temperature = 0.4f
            )
        )

        val response = apiService.generateContent(apiKey, request)
        val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            ?: throw IOException("No response returned from the model")

        return RetrofitClient.moshi.adapter(NoteResponse::class.java).fromJson(text)
            ?: throw IOException("Failed to parse NoteResponse JSON")
    }

    suspend fun generateQuiz(notesContent: String, numQuestions: Int): QuizResponse {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val systemInstruction = "Create $numQuestions multiple choice quiz questions based on the provided material with options (as array) and correct answer index (0-indexed)."
        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = "Material:\n$notesContent\n\nGenerate Quiz.")))),
            generationConfig = GenerationConfig(
                responseMimeType = "application/json",
                temperature = 0.5f
            ),
            systemInstruction = Content(parts = listOf(Part(text = systemInstruction)))
        )

        val response = apiService.generateContent(apiKey, request)
        val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            ?: throw IOException("No response returned from the model")

        return RetrofitClient.moshi.adapter(QuizResponse::class.java).fromJson(text)
            ?: throw IOException("Failed to parse QuizResponse JSON")
    }

    suspend fun generateFlashcards(notesContent: String): FlashcardResponse {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val systemInstruction = "Generate structured Flashcards with 'front' containing a question/concept and 'back' containing its answer/definition based on the provided notes."
        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = "Notes:\n$notesContent\n\nGenerate Flashcards.")))),
            generationConfig = GenerationConfig(
                responseMimeType = "application/json",
                temperature = 0.5f
            ),
            systemInstruction = Content(parts = listOf(Part(text = systemInstruction)))
        )

        val response = apiService.generateContent(apiKey, request)
        val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            ?: throw IOException("No response returned from the model")

        return RetrofitClient.moshi.adapter(FlashcardResponse::class.java).fromJson(text)
            ?: throw IOException("Failed to parse FlashcardResponse JSON")
    }

    suspend fun translateNotes(content: String, targetLanguage: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val systemInstruction = "Translate the entire provided study notes and summary into the requested language completely: $targetLanguage. Keep the same structure, headers, and bulleted organization."
        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = "Translate to $targetLanguage:\n\n$content")))),
            generationConfig = GenerationConfig(
                temperature = 0.3f
            ),
            systemInstruction = Content(parts = listOf(Part(text = systemInstruction)))
        )

        val response = apiService.generateContent(apiKey, request)
        return response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            ?: throw IOException("Failed to get translated response")
    }
}
